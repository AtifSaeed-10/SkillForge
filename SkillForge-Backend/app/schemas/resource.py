from pydantic import BaseModel, ConfigDict


class ResourceOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    resource_id: int
    title: str
    description: str | None = None
    resource_type: str
    url: str
    provider: str | None = None
    is_free: bool
    sort_order: int = 0
