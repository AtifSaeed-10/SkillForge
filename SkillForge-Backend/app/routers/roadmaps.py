from fastapi import APIRouter, Query, Response, status

from app.core.dependencies import CurrentUser, DbSession, OptionalUser
from app.schemas.career import CareerOut, LevelOut
from app.schemas.roadmap import EnrollmentOut, RoadmapDetail, RoadmapSummary, RoadmapTree
from app.services import roadmap_service

router = APIRouter(prefix="/roadmaps", tags=["Roadmaps"])


@router.get("", response_model=list[RoadmapSummary])
def list_roadmaps(db: DbSession, career_id: int | None = Query(None), level_id: int | None = Query(None)):
    """Published roadmaps only. Optional filters: career_id, level_id."""
    return roadmap_service.list_roadmaps(db, career_id, level_id)


@router.get("/{roadmap_id}", response_model=RoadmapDetail)
def get_roadmap(roadmap_id: int, db: DbSession):
    roadmap, career, level, node_count = roadmap_service.get_roadmap_row(db, roadmap_id)
    return RoadmapDetail(
        roadmap_id=roadmap.roadmap_id, title=roadmap.title, description=roadmap.description,
        estimated_hours=roadmap.estimated_hours, node_count=node_count,
        career=CareerOut.model_validate(career), level=LevelOut.model_validate(level))


@router.get("/{roadmap_id}/tree", response_model=RoadmapTree)
def roadmap_tree(roadmap_id: int, db: DbSession, user: OptionalUser):
    """Nested nodes with prerequisites and resources. Send a token to also get `user_status` per node."""
    row = roadmap_service.get_roadmap_row(db, roadmap_id)
    return RoadmapTree(roadmap=roadmap_service._to_summary(row),
                       nodes=roadmap_service.build_tree(db, roadmap_id, user))


@router.post("/{roadmap_id}/enroll", response_model=EnrollmentOut, status_code=status.HTTP_201_CREATED)
def enroll(roadmap_id: int, db: DbSession, user: CurrentUser, response: Response):
    """201 = new enrollment. Re-enrolling in a paused roadmap resumes it and returns 200."""
    enrollment, created = roadmap_service.enroll(db, user, roadmap_id)
    if not created:
        response.status_code = status.HTTP_200_OK
    return enrollment
