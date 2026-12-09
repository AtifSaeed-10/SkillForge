from fastapi import APIRouter, HTTPException, status
from sqlalchemy import select

from app.core.dependencies import CurrentUser, DbSession
from app.models import RoadmapNode, UserNodeProgress
from app.schemas.progress import (
    NodeProgressOut, NodeProgressUpdateOut, OverallProgressOut, ProgressUpdate, RoadmapProgressOut,
)
from app.services import progress_service as svc

router = APIRouter(prefix="/users/me", tags=["Progress"])


@router.get("/progress", response_model=OverallProgressOut)
def overall_progress(db: DbSession, user: CurrentUser):
    items = svc.enrolled_roadmaps(db, user)
    return OverallProgressOut(enrolled_roadmaps=len(items),
                              completed_roadmaps=sum(1 for i in items if i.status == "completed"),
                              roadmaps=items)


@router.get("/roadmaps/{roadmap_id}/progress", response_model=RoadmapProgressOut)
def roadmap_progress(roadmap_id: int, db: DbSession, user: CurrentUser):
    enrollment = svc.get_enrollment(db, user.user_id, roadmap_id)
    if not enrollment:
        raise HTTPException(status.HTTP_404_NOT_FOUND, "You are not enrolled in this roadmap")
    rows = db.execute(
        select(RoadmapNode, UserNodeProgress)
        .outerjoin(UserNodeProgress, (UserNodeProgress.node_id == RoadmapNode.node_id) & (UserNodeProgress.user_id == user.user_id))
        .where(RoadmapNode.roadmap_id == roadmap_id)
        .order_by(RoadmapNode.sort_order, RoadmapNode.node_id)).all()
    return RoadmapProgressOut(
        summary=svc.compute_summary(db, user.user_id, roadmap_id, enrollment.status),
        nodes=[svc.node_progress_out(n, p) for n, p in rows])


@router.get("/nodes/{node_id}/progress", response_model=NodeProgressOut)
def node_progress(node_id: int, db: DbSession, user: CurrentUser):
    node = svc.get_visible_node(db, node_id)
    svc.require_enrollment(db, user, node.roadmap_id)
    row = db.scalar(select(UserNodeProgress).where(
        UserNodeProgress.user_id == user.user_id, UserNodeProgress.node_id == node_id))
    return svc.node_progress_out(node, row)


@router.put("/nodes/{node_id}/progress", response_model=NodeProgressUpdateOut)
def update_node_progress(node_id: int, body: ProgressUpdate, db: DbSession, user: CurrentUser):
    node_out, summary = svc.update_node_progress(db, user, node_id, body.status)
    return NodeProgressUpdateOut(node=node_out, roadmap_progress=summary)
