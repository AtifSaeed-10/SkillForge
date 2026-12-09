from datetime import date, datetime
from decimal import Decimal

from sqlalchemy import BigInteger, Date, DateTime, ForeignKey, Numeric, func, text
from sqlalchemy.orm import Mapped, mapped_column, relationship

from app.db.database import Base


class WeeklyGoal(Base):
    __tablename__ = "weekly_goals"

    goal_id: Mapped[int] = mapped_column(BigInteger, primary_key=True)
    user_id: Mapped[int] = mapped_column(BigInteger, ForeignKey("users.user_id", ondelete="CASCADE"))
    week_start: Mapped[date] = mapped_column(Date)
    target_hours: Mapped[Decimal] = mapped_column(Numeric(6, 2), server_default=text("5"))
    completed_hours: Mapped[Decimal] = mapped_column(Numeric(6, 2), server_default=text("0"))
    created_at: Mapped[datetime] = mapped_column(DateTime(timezone=True), server_default=func.now())

    user = relationship("User", back_populates="weekly_goals")
