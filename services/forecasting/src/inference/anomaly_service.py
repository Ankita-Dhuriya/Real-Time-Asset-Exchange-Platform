"""Python implementation placeholder: services/forecasting/src/inference/anomaly_service.py."""
from src.config import settings
from src.models.anomaly_detector import (
    AnomalyDetector,
)
from src.schemas.prediction import (
    AnomalyRequest,
    AnomalyResponse,
    AnomalyPoint,
)


class AnomalyService:

    def __init__(self) -> None:
        self.detector = AnomalyDetector(
            settings.anomaly_z_threshold
        )

    def detect(
        self,
        request: AnomalyRequest,
    ) -> AnomalyResponse:

        points = self.detector.detect(
            request.values
        )

        return AnomalyResponse(
            asset_id=request.asset_id,
            anomaly_count=sum(
                point.is_anomaly
                for point in points
            ),
            points=[
                AnomalyPoint(
                    index=point.index,
                    value=point.value,
                    z_score=point.z_score,
                    is_anomaly=point.is_anomaly,
                )
                for point in points
            ],
        )