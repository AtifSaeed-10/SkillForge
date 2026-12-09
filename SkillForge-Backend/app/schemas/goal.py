from datetime import date, datetime
from decimal import Decimal

from pydantic import BaseModel, ConfigDict, Field, field_validator

MAX_WEEKLY_HOURS = Decimal("100")


def _check_hours(v: Decimal) -> Decimal:
    if v <= 0 or v > MAX_WEEKLY_HOURS:
        raise ValueError(f"target_hours must be greater than 0 and at most {MAX_WEEKLY_HOURS}")
    return v


class GoalCreate(BaseModel):
    target_hours: Decimal = Field(decimal_places=2)
    week_start: date | None = Field(default=None, description="A Monday. Defaults to the current week.")

    @field_validator("target_hours")
    @classmethod
    def _check(cls, v: Decimal) -> Decimal:
        return _check_hours(v)


class GoalUpdate(BaseModel):
    """Only the target can be edited. completed_hours is derived from real progress."""
    target_hours: Decimal = Field(decimal_places=2)

    @field_validator("target_hours")
    @classmethod
    def _check(cls, v: Decimal) -> Decimal:
        return _check_hours(v)


class GoalOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    goal_id: int
    week_start: date
    target_hours: float
    completed_hours: float
    remaining_hours: float
    progress_percentage: float
    created_at: datetime
