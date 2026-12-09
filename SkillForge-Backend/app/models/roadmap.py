from datetime import datetime

from sqlalchemy import BigInteger, Boolean, DateTime, ForeignKey, Integer, String, Text, func, text
from sqlalchemy.orm import Mapped, mapped_column, relationship

from app.db.database import Base


class Roadmap(Base):
    __tablename__ = "roadmaps"

    roadmap_id: Mapped[int] = mapped_column(BigInteger, primary_key=True)
    career_id: Mapped[int] = mapped_column(BigInteger, ForeignKey("careers.career_id"))
    level_id: Mapped[int] = mapped_column(BigInteger, ForeignKey("skill_levels.level_id"))
    title: Mapped[str] = mapped_column(String(255))
    description: Mapped[str | None] = mapped_column(Text)
    estimated_hours: Mapped[int | None] = mapped_column(Integer)
    is_published: Mapped[bool] = mapped_column(Boolean, server_default=text("true"))
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())

    career = relationship("Career", back_populates="roadmaps")
    level = relationship("SkillLevel", back_populates="roadmaps")
    nodes = relationship("RoadmapNode", back_populates="roadmap", cascade="all, delete-orphan", passive_deletes=True)
