"""Anomaly inference service preventing invalid anomaly scores from leaving the boundary."""
from __future__ import annotations

import math

from src.config import settings
from src.models.anomaly_detector import (
    AnomalyDetector,
)
from src.schemas.prediction import (
    AnomalyPoint,
    AnomalyRequest,
    AnomalyResponse,
)


class AnomalyService:

    def __init__(
        self,
        detector: AnomalyDetector | None = None,
    ) -> None:
        self.detector = detector or AnomalyDetector(
            settings.anomaly_z_threshold
        )

    def detect(
        self,
        request: AnomalyRequest,
    ) -> AnomalyResponse:
        if not request.values:
            raise ValueError("request.values must not be empty")

        raw_points = self.detector.detect(request.values)

        sanitized_points: list[AnomalyPoint] = []
        for idx, point in enumerate(raw_points):
            value = point.value if math.isfinite(point.value) else 0.0
            if math.isfinite(point.z_score):
                z_score = point.z_score
                is_anomaly = point.is_anomaly
            else:
                z_score = 0.0
                is_anomaly = False

            sanitized_points.append(
                AnomalyPoint(
                    index=point.index if point.index >= 0 else idx,
                    value=value,
                    z_score=z_score,
                    is_anomaly=is_anomaly,
                )
            )

        anomaly_count = sum(1 for pt in sanitized_points if pt.is_anomaly)

        return AnomalyResponse(
            asset_id=request.asset_id,
            anomaly_count=anomaly_count,
            points=sanitized_points,
        )