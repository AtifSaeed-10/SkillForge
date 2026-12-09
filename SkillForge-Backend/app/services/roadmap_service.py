"""Roadmap queries: summaries, tree building and enrollment."""
from fastapi import HTTPException, status
from sqlalchemy import func, select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

from app.models import (
    Career, LearningResource, NodePrerequisite, NodeResource, Roadmap, RoadmapNode,
    SkillLevel, User, UserNodeProgress, UserRoadmapEnrollment,
)
from app.schemas.node import NodeRef, TreeNode
from app.schemas.resource import ResourceOut
from app.schemas.roadmap import RoadmapSummary


def _summary_query():
    node_counts = (select(RoadmapNode.roadmap_id, func.count().label("n"))
                   .group_by(RoadmapNode.roadmap_id).subquery())
    return (select(Roadmap, Career, SkillLevel, func.coalesce(node_counts.c.n, 0))
            .join(Career, Career.career_id == Roadmap.career_id)
            .join(SkillLevel, SkillLevel.level_id == Roadmap.level_id)
            .outerjoin(node_counts, node_counts.c.roadmap_id == Roadmap.roadmap_id))


def _to_summary(row) -> RoadmapSummary:
    r, c, l, n = row
    return RoadmapSummary(roadmap_id=r.roadmap_id, career_id=c.career_id, career_title=c.title,
                          level_id=l.level_id, level_name=l.name, title=r.title,
                          description=r.description, estimated_hours=r.estimated_hours, node_count=n)


def list_roadmaps(db: Session, career_id: int | None = None, level_id: int | None = None) -> list[RoadmapSummary]:
    q = _summary_query().where(Roadmap.is_published.is_(True), Career.is_active.is_(True))
    if career_id is not None:
        q = q.where(Roadmap.career_id == career_id)
    if level_id is not None:
        q = q.where(Roadmap.level_id == level_id)
    return [_to_summary(r) for r in db.execute(q.order_by(Roadmap.career_id, Roadmap.level_id, Roadmap.roadmap_id))]


def get_roadmap_row(db: Session, roadmap_id: int):
    """Published roadmap (+career, level, node count) or 404."""
    row = db.execute(_summary_query().where(Roadmap.roadmap_id == roadmap_id,
                                            Roadmap.is_published.is_(True),
                                            Career.is_active.is_(True))).first()
    if not row:
        raise HTTPException(status.HTTP_404_NOT_FOUND, "Roadmap not found")
    return row


def get_published_roadmap(db: Session, roadmap_id: int) -> Roadmap:
    return get_roadmap_row(db, roadmap_id)[0]


def node_refs_for(db: Session, node_ids: list[int]) -> dict[int, list[NodeRef]]:
    """prerequisites per node, in one query."""
    out: dict[int, list[NodeRef]] = {i: [] for i in node_ids}
    if not node_ids:
        return out
    rows = db.execute(
        select(NodePrerequisite.node_id, RoadmapNode)
        .join(RoadmapNode, RoadmapNode.node_id == NodePrerequisite.prerequisite_node_id)
        .where(NodePrerequisite.node_id.in_(node_ids))
        .order_by(RoadmapNode.sort_order, RoadmapNode.node_id))
    for nid, p in rows:
        out[nid].append(NodeRef.model_validate(p))
    return out


def resources_for(db: Session, node_ids: list[int]) -> dict[int, list[ResourceOut]]:
    """learning resources per node, in one query, ordered by node_resources.sort_order."""
    out: dict[int, list[ResourceOut]] = {i: [] for i in node_ids}
    if not node_ids:
        return out
    rows = db.execute(
        select(NodeResource.node_id, NodeResource.sort_order, LearningResource)
        .join(LearningResource, LearningResource.resource_id == NodeResource.resource_id)
        .where(NodeResource.node_id.in_(node_ids))
        .order_by(NodeResource.sort_order, LearningResource.resource_id))
    for nid, order, res in rows:
        d = ResourceOut.model_validate(res)
        d.sort_order = order
        out[nid].append(d)
    return out


def user_statuses(db: Session, user: User | None, node_ids: list[int]) -> dict[int, str]:
    if user is None or not node_ids:
        return {}
    rows = db.execute(select(UserNodeProgress.node_id, UserNodeProgress.status)
                      .where(UserNodeProgress.user_id == user.user_id, UserNodeProgress.node_id.in_(node_ids)))
    return {nid: st for nid, st in rows}


def build_tree(db: Session, roadmap_id: int, user: User | None) -> list[TreeNode]:
    """Load the roadmap's nodes with a fixed number of queries (no N+1) and nest them."""
    nodes = list(db.scalars(select(RoadmapNode).where(RoadmapNode.roadmap_id == roadmap_id)
                            .order_by(RoadmapNode.sort_order, RoadmapNode.node_id)))
    ids = [n.node_id for n in nodes]
    prereqs, resources, statuses = node_refs_for(db, ids), resources_for(db, ids), user_statuses(db, user, ids)

    by_id = {
        n.node_id: TreeNode(
            node_id=n.node_id, parent_node_id=n.parent_node_id, node_code=n.node_code, title=n.title,
            description=n.description, node_type=n.node_type, sort_order=n.sort_order,
            estimated_hours=n.estimated_hours, is_required=n.is_required,
            prerequisites=prereqs[n.node_id], resources=resources[n.node_id],
            user_status=(statuses.get(n.node_id, "not_started") if user else None),
        ) for n in nodes
    }
    roots: list[TreeNode] = []
    for n in nodes:  # already sorted, so children end up sorted too
        parent = by_id.get(n.parent_node_id) if n.parent_node_id else None
        (parent.children if parent else roots).append(by_id[n.node_id])
    return roots


# ------------------------------------------------------------------ enroll
def enroll(db: Session, user: User, roadmap_id: int) -> tuple[UserRoadmapEnrollment, bool]:
    """Returns (enrollment, created). Rules:
    active -> 409, completed -> 409, paused -> resumed (created=False)."""
    get_published_roadmap(db, roadmap_id)
    existing = db.scalar(select(UserRoadmapEnrollment).where(
        UserRoadmapEnrollment.user_id == user.user_id, UserRoadmapEnrollment.roadmap_id == roadmap_id))
    if existing:
        if existing.status == "paused":
            existing.status = "active"
            db.commit()
            return existing, False
        detail = "You have already completed this roadmap" if existing.status == "completed" \
            else "You are already enrolled in this roadmap"
        raise HTTPException(status.HTTP_409_CONFLICT, detail)

    enrollment = UserRoadmapEnrollment(user_id=user.user_id, roadmap_id=roadmap_id, status="active")
    db.add(enrollment)
    try:
        db.commit()
    except IntegrityError:
        db.rollback()
        raise HTTPException(status.HTTP_409_CONFLICT, "You are already enrolled in this roadmap")
    db.refresh(enrollment)
    return enrollment, True
