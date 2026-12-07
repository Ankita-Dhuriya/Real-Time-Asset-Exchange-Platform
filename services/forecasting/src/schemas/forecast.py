"""Python implementation placeholder: services/forecasting/src/schemas/forecast.py."""
from pydantic import BaseModel, Field


class ForecastRequest(BaseModel):
    asset_id: str = Field(
        min_length=1
    )

    horizon: int = Field(
        ge=1,
        le=168,
    )

    history: list[float] = Field(
        min_length=2
    )


class ForecastResponse(BaseModel):
    asset_id: str
    horizon: int
    predictions: list[float]
    model_name: str
    model_version: str
    method: str