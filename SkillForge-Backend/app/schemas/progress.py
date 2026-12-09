from datetime import datetime
from typing import Literal

from pydantic import BaseModel

from app.schemas.roadmap import RoadmapSummary


class ProgressUpdate(BaseModel):
    status: Literal["not_started", "started", "completed"]


class NodeProgressOut(BaseModel):
    node_id: int
    roadmap_id: int
    status: str
    started_at: datetime | None = None
    completed_at: datetime | None = None
    updated_at: datetime | None = None


class ProgressSummary(BaseModel):
    """Always recalculated from user_node_progress + roadmap_nodes."""
    roadmap_id: int
    total_nodes: int
    completed_nodes: int
    started_nodes: int
    not_started_nodes: int
    remaining_nodes: int          # total - completed
    required_nodes: int
    required_completed: int
    completion_percentage: float  # based on required nodes (all nodes if none are required)
    estimated_hours_total: int
    estimated_hours_completed: int
    enrollment_status: str


class EnrolledRoadmapOut(BaseModel):
    enrollment_id: int
    status: str
    enrolled_at: datetime
    completed_at: datetime | None = None
    roadmap: RoadmapSummary
    progress: ProgressSummary


class RoadmapProgressOut(BaseModel):
    summary: ProgressSummary
    nodes: list[NodeProgressOut]


class OverallProgressOut(BaseModel):
    enrolled_roadmaps: int
    completed_roadmaps: int
    roadmaps: list[EnrolledRoadmapOut]


class NodeProgressUpdateOut(BaseModel):
    node: NodeProgressOut
    roadmap_progress: ProgressSummary
