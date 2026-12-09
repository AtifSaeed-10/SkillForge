from datetime import datetime

from sqlalchemy import BigInteger, DateTime, ForeignKey, String, func, text
from sqlalchemy.orm import Mapped, mapped_column, relationship

from app.db.database import Base

ENROLLMENT_STATUSES = ("active", "completed", "paused")


class UserRoadmapEnrollment(Base):
    __tablename__ = "user_roadmap_enrollments"

    enrollment_id: Mapped[int] = mapped_column(BigInteger, primary_key=True)
    user_id: Mapped[int] = mapped_column(BigInteger, ForeignKey("users.user_id", ondelete="CASCADE"))
    roadmap_id: Mapped[int] = mapped_column(BigInteger, ForeignKey("roadmaps.roadmap_id", ondelete="CASCADE"))
    enrolled_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())
    status: Mapped[str] = mapped_column(String(50), server_default=text("'active'"))
    completed_at: Mapped[datetime | None] = mapped_column(DateTime(timezone=True))

    user = relationship("User", back_populates="enrollments")
    roadmap = relationship("Roadmap")
