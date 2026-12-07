"""Anomaly detector guarding against NaN, inf, and unstable variance scores."""
from __future__ import annotations

from dataclasses import dataclass
import math


MAX_ABS_Z_SCORE = 1_000.0
MIN_STD_EPSILON = 1e-12


@dataclass(frozen=True)
class AnomalyPoint:
    index: int
    value: float
    z_score: float
    is_anomaly: bool

    def __post_init__(self) -> None:
        if self.index < 0:
            raise ValueError("index must be non-negative")
        if not math.isfinite(self.value):
            raise ValueError("value must be finite")
        if not math.isfinite(self.z_score):
            raise ValueError("z_score must be finite")


class AnomalyDetector:

    def __init__(
        self,
        z_threshold: float = 3.0,
    ) -> None:
        if not math.isfinite(z_threshold) or z_threshold <= 0:
            raise ValueError("z_threshold must be a positive finite number")

        self.z_threshold = float(z_threshold)

    def detect(
        self,
        values: list[float],
    ) -> list[AnomalyPoint]:
        if not values:
            return []

        numeric_values: list[float | None] = []
        for raw in values:
            try:
                val = float(raw)
            except (TypeError, ValueError):
                numeric_values.append(None)
                continue
            numeric_values.append(val if math.isfinite(val) else None)

        finite_values = [v for v in numeric_values if v is not None]
        if len(finite_values) < 2:
            return [
                AnomalyPoint(
                    index=idx,
                    value=val if val is not None else 0.0,
                    z_score=0.0,
                    is_anomaly=False,
                )
                for idx, val in enumerate(numeric_values)
            ]

        mean = sum(finite_values) / len(finite_values)
        variance = (
            sum((v - mean) ** 2 for v in finite_values) / len(finite_values)
        )

        if not math.isfinite(variance) or variance <= 0.0:
            return [
                AnomalyPoint(
                    index=idx,
                    value=val if val is not None else 0.0,
                    z_score=0.0,
                    is_anomaly=False,
                )
                for idx, val in enumerate(numeric_values)
            ]

        std = math.sqrt(variance)
        if not math.isfinite(std) or std < MIN_STD_EPSILON:
            return [
                AnomalyPoint(
                    index=idx,
                    value=val if val is not None else 0.0,
                    z_score=0.0,
                    is_anomaly=False,
                )
                for idx, val in enumerate(numeric_values)
            ]

        points: list[AnomalyPoint] = []
        for idx, val in enumerate(numeric_values):
            if val is None:
                points.append(
                    AnomalyPoint(
                        index=idx,
                        value=0.0,
                        z_score=0.0,
                        is_anomaly=False,
                    )
                )
                continue

            raw_z = (val - mean) / std
            if not math.isfinite(raw_z):
                points.append(
                    AnomalyPoint(
                        index=idx,
                        value=val,
                        z_score=0.0,
                        is_anomaly=False,
                    )
                )
                continue

            clamped_z = max(-MAX_ABS_Z_SCORE, min(MAX_ABS_Z_SCORE, raw_z))
            rounded_z = round(clamped_z, 4)
            if not math.isfinite(rounded_z):
                rounded_z = 0.0

            is_anomaly = abs(rounded_z) >= self.z_threshold
            points.append(
                AnomalyPoint(
                    index=idx,
                    value=val,
                    z_score=rounded_z,
                    is_anomaly=is_anomaly,
                )
            )

        return points