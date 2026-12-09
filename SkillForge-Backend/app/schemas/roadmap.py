from datetime import datetime

from pydantic import BaseModel

from app.schemas.career import CareerOut, LevelOut
from app.schemas.node import TreeNode


class RoadmapSummary(BaseModel):
    roadmap_id: int
    career_id: int
    career_title: str
    level_id: int
    level_name: str
    title: str
    description: str | None = None
    estimated_hours: int | None = None
    node_count: int = 0


class RoadmapDetail(BaseModel):
    roadmap_id: int
    title: str
    description: str | None = None
    estimated_hours: int | None = None
    node_count: int = 0
    career: CareerOut
    level: LevelOut


class RoadmapTree(BaseModel):
    roadmap: RoadmapSummary
    nodes: list[TreeNode]


class EnrollmentOut(BaseModel):
    enrollment_id: int
    roadmap_id: int
    status: str
    enrolled_at: datetime
    completed_at: datetime | None = None
