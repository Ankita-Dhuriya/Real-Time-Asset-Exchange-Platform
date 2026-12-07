"""Python implementation placeholder: services/forecasting/src/schemas/prediction.py."""
from pydantic import BaseModel, Field


class AnomalyRequest(BaseModel):
    asset_id: str = Field(
        min_length=1
    )

    values: list[float] = Field(
        min_length=1
    )


class AnomalyPoint(BaseModel):
    index: int
    value: float
    z_score: float
    is_anomaly: bool


class AnomalyResponse(BaseModel):
    asset_id: str
    anomaly_count: int
    points: list[AnomalyPoint]