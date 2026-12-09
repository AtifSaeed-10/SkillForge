from fastapi import APIRouter

from app.core.dependencies import DbSession, OptionalUser
from app.models import Roadmap
from app.schemas.node import ChildNodeOut, NodeDetail, NodeRef
from app.schemas.resource import ResourceOut
from app.services import progress_service, roadmap_service

router = APIRouter(prefix="/nodes", tags=["Nodes"])


@router.get("/{node_id}", response_model=NodeDetail)
def get_node(node_id: int, db: DbSession, user: OptionalUser):
    node = progress_service.get_visible_node(db, node_id)
    roadmap = db.get(Roadmap, node.roadmap_id)
    prereqs = roadmap_service.node_refs_for(db, [node_id])[node_id]
    resources = roadmap_service.resources_for(db, [node_id])[node_id]
    status_map = roadmap_service.user_statuses(db, user, [node_id])
    return NodeDetail(
        node_id=node.node_id, roadmap_id=node.roadmap_id, roadmap_title=roadmap.title, node_code=node.node_code,
        title=node.title, description=node.description, node_type=node.node_type, sort_order=node.sort_order,
        estimated_hours=node.estimated_hours, is_required=node.is_required,
        parent=NodeRef.model_validate(node.parent) if node.parent else None,
        children=[ChildNodeOut.model_validate(c) for c in node.children],
        prerequisites=prereqs, resources=resources,
        user_status=(status_map.get(node_id, "not_started") if user else None))


@router.get("/{node_id}/resources", response_model=list[ResourceOut])
def node_resources(node_id: int, db: DbSession):
    progress_service.get_visible_node(db, node_id)
    return roadmap_service.resources_for(db, [node_id])[node_id]


@router.get("/{node_id}/prerequisites", response_model=list[NodeRef])
def node_prerequisites(node_id: int, db: DbSession):
    progress_service.get_visible_node(db, node_id)
    return roadmap_service.node_refs_for(db, [node_id])[node_id]
