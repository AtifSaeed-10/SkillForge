"""Import every model so SQLAlchemy knows about all mappings."""
from app.models.career import Career
from app.models.enrollment import UserRoadmapEnrollment
from app.models.learning_resource import LearningResource, NodeResource
from app.models.node_progress import UserNodeProgress
from app.models.roadmap import Roadmap
from app.models.roadmap_node import NodePrerequisite, RoadmapNode
from app.models.skill_level import SkillLevel
from app.models.user import User
from app.models.weekly_goal import WeeklyGoal

__all__ = [
    "Career", "UserRoadmapEnrollment", "LearningResource", "NodeResource", "UserNodeProgress",
    "Roadmap", "NodePrerequisite", "RoadmapNode", "SkillLevel", "User", "WeeklyGoal",
]
