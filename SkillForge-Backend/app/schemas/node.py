from __future__ import annotations

from pydantic import BaseModel, ConfigDict

from app.schemas.resource import ResourceOut


class NodeRef(BaseModel):
    """Small reference to another node (parent / prerequisite / child)."""
    model_config = ConfigDict(from_attributes=True)

    node_id: int
    node_code: str
    title: str
    node_type: str | None = None


class ChildNodeOut(NodeRef):
    sort_order: int = 0
    estimated_hours: int | None = None
    is_required: bool = True


class NodeDetail(BaseModel):
    node_id: int
    roadmap_id: int
    roadmap_title: str
    node_code: str
    title: str
    description: str | None = None
    node_type: str
    sort_order: int
    estimated_hours: int | None = None
    is_required: bool
    parent: NodeRef | None = None
    children: list[ChildNodeOut] = []
    prerequisites: list[NodeRef] = []
    resources: list[ResourceOut] = []
    user_status: str | None = None  # only filled when a valid token is sent


class TreeNode(BaseModel):
    node_id: int
    parent_node_id: int | None = None
    node_code: str
    title: str
    description: str | None = None
    node_type: str
    sort_order: int
    estimated_hours: int | None = None
    is_required: bool
    prerequisites: list[NodeRef] = []
    resources: list[ResourceOut] = []
    user_status: str | None = None  # only filled when a valid token is sent
    children: list[TreeNode] = []


TreeNode.model_rebuild()
