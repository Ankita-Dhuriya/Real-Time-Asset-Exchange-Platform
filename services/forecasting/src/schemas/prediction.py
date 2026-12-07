"""Prediction and anomaly schemas enforcing finite numeric scores."""
from __future__ import annotations

import math
from pydantic import BaseModel, Field, field_validator, model_validator


def _ensure_finite(value: float, field_name: str) -> float:
    if not math.isfinite(value):
        raise ValueError(f"{field_name} must be finite, got {value}")
    return value


class AnomalyRequest(BaseModel):
    asset_id: str = Field(min_length=1)
    values: list[float] = Field(min_length=1)

    @field_validator("values")
    @classmethod
    def validate_finite_values(cls, values: list[float]) -> list[float]:
        for idx, val in enumerate(values):
            _ensure_finite(val, f"values[{idx}]")
        return values


class AnomalyPoint(BaseModel):
    index: int = Field(ge=0)
    value: float
    z_score: float
    is_anomaly: bool

    @field_validator("value")
    @classmethod
    def validate_value(cls, value: float) -> float:
        return _ensure_finite(value, "value")

    @field_validator("z_score")
    @classmethod
    def validate_z_score(cls, z_score: float) -> float:
        return _ensure_finite(z_score, "z_score")


class AnomalyResponse(BaseModel):
    asset_id: str = Field(min_length=1)
    anomaly_count: int = Field(ge=0)
    points: list[AnomalyPoint]

    @model_validator(mode="after")
    def validate_counts_and_scores(self) -> "AnomalyResponse":
        computed_count = sum(1 for point in self.points if point.is_anomaly)
        if self.anomaly_count != computed_count:
            raise ValueError(
                f"anomaly_count ({self.anomaly_count}) does not match anomalous points ({computed_count})"
            )
        for idx, point in enumerate(self.points):
            _ensure_finite(point.value, f"points[{idx}].value")
            _ensure_finite(point.z_score, f"points[{idx}].z_score")
        return self