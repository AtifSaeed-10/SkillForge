from datetime import date
from decimal import Decimal

from fastapi import APIRouter, HTTPException, Query, status
from sqlalchemy import select
from sqlalchemy.exc import IntegrityError

from app.core.dependencies import CurrentUser, DbSession
from app.models import WeeklyGoal
from app.schemas.goal import GoalCreate, GoalOut, GoalUpdate
from app.services import progress_service as svc

router = APIRouter(prefix="/users/me/goals", tags=["Weekly goals"])


def _out(goal: WeeklyGoal) -> GoalOut:
    target, done = Decimal(goal.target_hours), Decimal(goal.completed_hours)
    pct = min(Decimal(100), done / target * 100) if target > 0 else Decimal(0)
    return GoalOut(goal_id=goal.goal_id, week_start=goal.week_start, target_hours=float(target),
                   completed_hours=float(done), remaining_hours=float(max(target - done, Decimal(0))),
                   progress_percentage=round(float(pct), 1), created_at=goal.created_at)


def _own_goal(db, user, goal_id: int) -> WeeklyGoal:
    goal = db.scalar(select(WeeklyGoal).where(WeeklyGoal.goal_id == goal_id, WeeklyGoal.user_id == user.user_id))
    if not goal:  # 404 (not 403) so we don't reveal whether another user's goal id exists
        raise HTTPException(status.HTTP_404_NOT_FOUND, "Goal not found")
    return goal


# NOTE: "/current" must be declared before "/{goal_id}" routes so it is not parsed as an id.
@router.get("/current", response_model=GoalOut)
def current_goal(db: DbSession, user: CurrentUser):
    ws = svc.current_week_start()
    goal = db.scalar(select(WeeklyGoal).where(WeeklyGoal.user_id == user.user_id, WeeklyGoal.week_start == ws))
    if not goal:
        raise HTTPException(status.HTTP_404_NOT_FOUND, "No goal set for the current week")
    return _out(goal)


@router.get("", response_model=list[GoalOut])
def list_goals(db: DbSession, user: CurrentUser, limit: int = Query(20, ge=1, le=100), offset: int = Query(0, ge=0)):
    rows = db.scalars(select(WeeklyGoal).where(WeeklyGoal.user_id == user.user_id)
                      .order_by(WeeklyGoal.week_start.desc()).limit(limit).offset(offset))
    return [_out(g) for g in rows]


@router.post("", response_model=GoalOut, status_code=status.HTTP_201_CREATED)
def create_goal(data: GoalCreate, db: DbSession, user: CurrentUser):
    ws: date = data.week_start or svc.current_week_start()
    if ws.weekday() != 0:
        raise HTTPException(422, "week_start must be a Monday")
    if db.scalar(select(WeeklyGoal.goal_id).where(WeeklyGoal.user_id == user.user_id, WeeklyGoal.week_start == ws)):
        raise HTTPException(status.HTTP_409_CONFLICT, "You already have a goal for this week")
    goal = WeeklyGoal(user_id=user.user_id, week_start=ws, target_hours=data.target_hours,
                      completed_hours=svc.hours_completed_in_week(db, user.user_id, ws))
    db.add(goal)
    try:
        db.commit()
    except IntegrityError:
        db.rollback()
        raise HTTPException(status.HTTP_409_CONFLICT, "You already have a goal for this week")
    db.refresh(goal)
    return _out(goal)


@router.put("/{goal_id}", response_model=GoalOut)
def update_goal(goal_id: int, data: GoalUpdate, db: DbSession, user: CurrentUser):
    goal = _own_goal(db, user, goal_id)
    goal.target_hours = data.target_hours
    db.commit()
    db.refresh(goal)
    return _out(goal)
