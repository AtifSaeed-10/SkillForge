from fastapi import APIRouter

from app.core.dependencies import CurrentUser, DbSession
from app.schemas.progress import EnrolledRoadmapOut
from app.services import progress_service

router = APIRouter(prefix="/users/me", tags=["Users"])


@router.get("/roadmaps", response_model=list[EnrolledRoadmapOut])
def my_roadmaps(db: DbSession, user: CurrentUser):
    """The caller's enrollments, each with a freshly calculated progress summary."""
    return progress_service.enrolled_roadmaps(db, user)
