from datetime import datetime

from sqlalchemy import BigInteger, Boolean, DateTime, ForeignKey, Integer, String, Text, func, text
from sqlalchemy.orm import Mapped, mapped_column, relationship

from app.db.database import Base

NODE_TYPES = ("module", "skill", "project", "milestone")


class RoadmapNode(Base):
    __tablename__ = "roadmap_nodes"

    node_id: Mapped[int] = mapped_column(BigInteger, primary_key=True)
    roadmap_id: Mapped[int] = mapped_column(BigInteger, ForeignKey("roadmaps.roadmap_id", ondelete="CASCADE"))
    parent_node_id: Mapped[int | None] = mapped_column(BigInteger, ForeignKey("roadmap_nodes.node_id"))
    node_code: Mapped[str] = mapped_column(String(255))
    title: Mapped[str] = mapped_column(String(255))
    description: Mapped[str | None] = mapped_column(Text)
    node_type: Mapped[str] = mapped_column(String(50), server_default=text("'skill'"))
    sort_order: Mapped[int] = mapped_column(Integer, server_default=text("0"))
    estimated_hours: Mapped[int | None] = mapped_column(Integer)
    is_required: Mapped[bool] = mapped_column(Boolean, server_default=text("true"))
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())

    roadmap = relationship("Roadmap", back_populates="nodes")
    parent = relationship("RoadmapNode", remote_side=[node_id], back_populates="children")
    children = relationship("RoadmapNode", back_populates="parent", order_by="RoadmapNode.sort_order")


class NodePrerequisite(Base):
    """Association table: `node_id` requires `prerequisite_node_id` to be completed first."""
    __tablename__ = "node_prerequisites"

    node_id: Mapped[int] = mapped_column(BigInteger, ForeignKey("roadmap_nodes.node_id", ondelete="CASCADE"), primary_key=True)
    prerequisite_node_id: Mapped[int] = mapped_column(BigInteger, ForeignKey("roadmap_nodes.node_id", ondelete="CASCADE"), primary_key=True)
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())
