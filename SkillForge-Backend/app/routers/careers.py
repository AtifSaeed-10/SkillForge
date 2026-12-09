from fastapi import APIRouter, HTTPException, Query, status
from sqlalchemy import select

from app.core.dependencies import DbSession
from app.models import Career
from app.schemas.career import CareerOut
from app.schemas.roadmap import RoadmapSummary
from app.services import roadmap_service

router = APIRouter(prefix="/careers", tags=["Careers"])


def _active_career(db, career_id: int) -> Career:
    career = db.scalar(select(Career).where(Career.career_id == career_id, Career.is_active.is_(True)))
    if not career:
        raise HTTPException(status.HTTP_404_NOT_FOUND, "Career not found")
    return career


@router.get("", response_model=list[CareerOut])
def list_careers(db: DbSession):
    return db.scalars(select(Career).where(Career.is_active.is_(True)).order_by(Career.career_id)).all()


@router.get("/{career_id}", response_model=CareerOut)
def get_career(career_id: int, db: DbSession):
    return _active_career(db, career_id)


@router.get("/{career_id}/roadmaps", response_model=list[RoadmapSummary])
def career_roadmaps(career_id: int, db: DbSession, level_id: int | None = Query(None)):
    _active_career(db, career_id)
    return roadmap_service.list_roadmaps(db, career_id=career_id, level_id=level_id)
