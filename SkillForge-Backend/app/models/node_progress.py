from datetime import datetime

from sqlalchemy import BigInteger, DateTime, ForeignKey, String, func, text
from sqlalchemy.orm import Mapped, mapped_column, relationship

from app.db.database import Base

PROGRESS_STATUSES = ("not_started", "started", "completed")


class UserNodeProgress(Base):
    __tablename__ = "user_node_progress"

    progress_id: Mapped[int] = mapped_column(BigInteger, primary_key=True)
    user_id: Mapped[int] = mapped_column(BigInteger, ForeignKey("users.user_id", ondelete="CASCADE"))
    node_id: Mapped[int] = mapped_column(BigInteger, ForeignKey("roadmap_nodes.node_id", ondelete="CASCADE"))
    status: Mapped[str] = mapped_column(String(50), server_default=text("'not_started'"))
    started_at: Mapped[datetime | None] = mapped_column(DateTime(timezone=True))
    completed_at: Mapped[datetime | None] = mapped_column(DateTime(timezone=True))
    updated_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now(), onupdate=func.now())

    user = relationship("User", back_populates="node_progress")
    node = relationship("RoadmapNode")
