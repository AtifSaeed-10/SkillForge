"""Progress tracking rules. Every number is recalculated from the database each time.

Rules (also documented in the README):
 1. You can only change progress for a node whose roadmap you are enrolled in.
 2. A paused enrollment is read-only (resume it first by enrolling again).
 3. A node can only be set to started/completed when ALL its prerequisites are completed.
    Moving a node back to not_started is always allowed.
 4. started_at is set the first time a node leaves not_started; completed_at when it
    becomes completed. Going back to started clears completed_at; going back to
    not_started clears both.
 5. The enrollment becomes `completed` automatically when every required node is
    completed (all nodes if none are marked required), and returns to `active`
    if the user later un-completes a node.
 6. Weekly-goal completed_hours = sum of estimated_hours of the nodes the user
    completed during that week (Mon-Sun, UTC). It is recalculated, never typed in.
"""
from datetime import date, datetime, time, timedelta, timezone

from fastapi import HTTPException, status
from sqlalchemy import case, func, select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

from app.models import (
    NodePrerequisite, Roadmap, RoadmapNode, User, UserNodeProgress, UserRoadmapEnrollment, WeeklyGoal,
)
from app.schemas.node import NodeRef
from app.schemas.progress import EnrolledRoadmapOut, NodeProgressOut, ProgressSummary
from app.services.roadmap_service import _summary_query, _to_summary


# -------------------------------------------------------------- dates
def utc_now() -> datetime:
    return datetime.now(timezone.utc)


def week_start_of(d: date | datetime) -> date:
    d = d.astimezone(timezone.utc).date() if isinstance(d, datetime) else d
    return d - timedelta(days=d.weekday())  # Monday


def current_week_start() -> date:
    return week_start_of(utc_now())


# ------------------------------------------------------------ summaries
def get_enrollment(db: Session, user_id: int, roadmap_id: int) -> UserRoadmapEnrollment | None:
    return db.scalar(select(UserRoadmapEnrollment).where(
        UserRoadmapEnrollment.user_id == user_id, UserRoadmapEnrollment.roadmap_id == roadmap_id))


def compute_summary(db: Session, user_id: int, roadmap_id: int, enrollment_status: str) -> ProgressSummary:
    st = func.coalesce(UserNodeProgress.status, "not_started")
    done = st == "completed"
    row = db.execute(
        select(
            func.count(),
            func.count().filter(done),
            func.count().filter(st == "started"),
            func.count().filter(RoadmapNode.is_required.is_(True)),
            func.count().filter(RoadmapNode.is_required.is_(True), done),
            func.coalesce(func.sum(RoadmapNode.estimated_hours), 0),
            func.coalesce(func.sum(case((done, RoadmapNode.estimated_hours), else_=0)), 0),
        )
        .select_from(RoadmapNode)
        .outerjoin(UserNodeProgress, (UserNodeProgress.node_id == RoadmapNode.node_id) & (UserNodeProgress.user_id == user_id))
        .where(RoadmapNode.roadmap_id == roadmap_id)
    ).one()
    total, completed, started, req_total, req_done, hours_total, hours_done = row
    # percentage is based on required nodes; fall back to all nodes if none are required
    denom, numer = (req_total, req_done) if req_total else (total, completed)
    pct = round(100.0 * numer / denom, 1) if denom else 0.0
    return ProgressSummary(
        roadmap_id=roadmap_id, total_nodes=total, completed_nodes=completed, started_nodes=started,
        not_started_nodes=total - completed - started, remaining_nodes=total - completed,
        required_nodes=req_total, required_completed=req_done, completion_percentage=pct,
        estimated_hours_total=int(hours_total), estimated_hours_completed=int(hours_done),
        enrollment_status=enrollment_status,
    )


def _is_finished(s: ProgressSummary) -> bool:
    denom = s.required_nodes or s.total_nodes
    numer = s.required_completed if s.required_nodes else s.completed_nodes
    return denom > 0 and numer == denom


def sync_enrollment_status(enrollment: UserRoadmapEnrollment, summary: ProgressSummary) -> ProgressSummary:
    if enrollment.status == "paused":
        return summary
    if _is_finished(summary) and enrollment.status != "completed":
        enrollment.status, enrollment.completed_at = "completed", utc_now()
    elif not _is_finished(summary) and enrollment.status == "completed":
        enrollment.status, enrollment.completed_at = "active", None
    summary.enrollment_status = enrollment.status
    return summary


def enrolled_roadmaps(db: Session, user: User) -> list[EnrolledRoadmapOut]:
    rows = db.execute(
        _summary_query().add_columns(UserRoadmapEnrollment)
        .join(UserRoadmapEnrollment, UserRoadmapEnrollment.roadmap_id == Roadmap.roadmap_id)
        .where(UserRoadmapEnrollment.user_id == user.user_id)
        .order_by(UserRoadmapEnrollment.enrolled_at.desc(), UserRoadmapEnrollment.enrollment_id.desc())
    ).all()
    out = []
    for r, c, l, n, e in rows:
        out.append(EnrolledRoadmapOut(
            enrollment_id=e.enrollment_id, status=e.status, enrolled_at=e.enrolled_at, completed_at=e.completed_at,
            roadmap=_to_summary((r, c, l, n)),
            progress=compute_summary(db, user.user_id, r.roadmap_id, e.status)))
    return out


def node_progress_out(node: RoadmapNode, row: UserNodeProgress | None) -> NodeProgressOut:
    return NodeProgressOut(
        node_id=node.node_id, roadmap_id=node.roadmap_id,
        status=row.status if row else "not_started",
        started_at=row.started_at if row else None, completed_at=row.completed_at if row else None,
        updated_at=row.updated_at if row else None)


# ----------------------------------------------------------- node update
def get_visible_node(db: Session, node_id: int) -> RoadmapNode:
    """A node is visible only if its roadmap is published."""
    node = db.scalar(select(RoadmapNode).join(Roadmap, Roadmap.roadmap_id == RoadmapNode.roadmap_id)
                     .where(RoadmapNode.node_id == node_id, Roadmap.is_published.is_(True)))
    if not node:
        raise HTTPException(status.HTTP_404_NOT_FOUND, "Node not found")
    return node


def require_enrollment(db: Session, user: User, roadmap_id: int) -> UserRoadmapEnrollment:
    e = get_enrollment(db, user.user_id, roadmap_id)
    if not e:
        raise HTTPException(status.HTTP_403_FORBIDDEN, "You are not enrolled in the roadmap this node belongs to")
    return e


def _unmet_prerequisites(db: Session, user_id: int, node_id: int) -> list[NodeRef]:
    rows = db.scalars(
        select(RoadmapNode)
        .join(NodePrerequisite, NodePrerequisite.prerequisite_node_id == RoadmapNode.node_id)
        .outerjoin(UserNodeProgress, (UserNodeProgress.node_id == RoadmapNode.node_id) & (UserNodeProgress.user_id == user_id))
        .where(NodePrerequisite.node_id == node_id,
               func.coalesce(UserNodeProgress.status, "not_started") != "completed")
        .order_by(RoadmapNode.sort_order, RoadmapNode.node_id))
    return [NodeRef.model_validate(n) for n in rows]


def update_node_progress(db: Session, user: User, node_id: int, new_status: str) -> tuple[NodeProgressOut, ProgressSummary]:
    node = get_visible_node(db, node_id)
    enrollment = require_enrollment(db, user, node.roadmap_id)
    if enrollment.status == "paused":
        raise HTTPException(status.HTTP_409_CONFLICT, "This roadmap is paused. Enroll again to resume it before updating progress")

    if new_status != "not_started":
        unmet = _unmet_prerequisites(db, user.user_id, node_id)
        if unmet:
            names = ", ".join(f"{p.node_code} ({p.title})" for p in unmet)
            raise HTTPException(status.HTTP_409_CONFLICT, f"Complete the prerequisites first: {names}")

    row = db.scalar(select(UserNodeProgress).where(
        UserNodeProgress.user_id == user.user_id, UserNodeProgress.node_id == node_id))
    now = utc_now()
    old_completed_at = row.completed_at if row else None
    if row is None:
        row = UserNodeProgress(user_id=user.user_id, node_id=node_id)
        db.add(row)

    if new_status == "not_started":
        row.started_at = row.completed_at = None
    elif new_status == "started":
        row.started_at = row.started_at or now
        row.completed_at = None
    else:  # completed
        row.started_at = row.started_at or now
        row.completed_at = row.completed_at if row.status == "completed" and row.completed_at else now
    row.status = new_status
    row.updated_at = now

    try:
        db.flush()
        summary = sync_enrollment_status(enrollment, compute_summary(db, user.user_id, node.roadmap_id, enrollment.status))
        # keep weekly goals in step with real completions (old and new week)
        for ts in (old_completed_at, row.completed_at):
            if ts:
                recalc_goal_hours(db, user.user_id, week_start_of(ts))
        db.commit()
    except IntegrityError:
        db.rollback()
        raise HTTPException(status.HTTP_409_CONFLICT, "Progress was changed by another request, please retry")
    db.refresh(row)
    return node_progress_out(node, row), summary


# ------------------------------------------------------------ weekly goals
def hours_completed_in_week(db: Session, user_id: int, week_start: date):
    start = datetime.combine(week_start, time.min, tzinfo=timezone.utc)
    return db.scalar(
        select(func.coalesce(func.sum(RoadmapNode.estimated_hours), 0))
        .select_from(UserNodeProgress)
        .join(RoadmapNode, RoadmapNode.node_id == UserNodeProgress.node_id)
        .where(UserNodeProgress.user_id == user_id, UserNodeProgress.status == "completed",
               UserNodeProgress.completed_at >= start, UserNodeProgress.completed_at < start + timedelta(days=7)))


def recalc_goal_hours(db: Session, user_id: int, week_start: date) -> None:
    """Recompute completed_hours for that week's goal (if the user has one)."""
    goal = db.scalar(select(WeeklyGoal).where(WeeklyGoal.user_id == user_id, WeeklyGoal.week_start == week_start))
    if goal:
        goal.completed_hours = hours_completed_in_week(db, user_id, week_start)
