from datetime import datetime

from pydantic import BaseModel, ConfigDict


class UserOut(BaseModel):
    """Public user data. Never includes password_hash."""
    model_config = ConfigDict(from_attributes=True)

    user_id: int
    full_name: str
    username: str
    email: str
    created_at: datetime
