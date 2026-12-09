from datetime import datetime

from sqlalchemy import BigInteger, Boolean, DateTime, ForeignKey, Integer, String, Text, func, text
from sqlalchemy.orm import Mapped, mapped_column

from app.db.database import Base

RESOURCE_TYPES = ("video", "course", "documentation", "article", "book", "practice")


class LearningResource(Base):
    __tablename__ = "learning_resources"

    resource_id: Mapped[int] = mapped_column(BigInteger, primary_key=True)
    title: Mapped[str] = mapped_column(String(255))
    description: Mapped[str | None] = mapped_column(Text)
    resource_type: Mapped[str] = mapped_column(String(50))
    url: Mapped[str] = mapped_column(Text)
    provider: Mapped[str | None] = mapped_column(String(255))
    is_free: Mapped[bool] = mapped_column(Boolean, server_default=text("true"))
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())


class NodeResource(Base):
    """Association table linking a node to a resource, with display order."""
    __tablename__ = "node_resources"

    node_id: Mapped[int] = mapped_column(BigInteger, ForeignKey("roadmap_nodes.node_id", ondelete="CASCADE"), primary_key=True)
    resource_id: Mapped[int] = mapped_column(BigInteger, ForeignKey("learning_resources.resource_id", ondelete="CASCADE"), primary_key=True)
    sort_order: Mapped[int] = mapped_column(Integer, server_default=text("0"))
