from pydantic import BaseModel, ConfigDict


class CareerOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    career_id: int
    title: str
    slug: str
    description: str | None = None
    icon: str | None = None


class LevelOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    level_id: int
    name: str
    description: str | None = None
