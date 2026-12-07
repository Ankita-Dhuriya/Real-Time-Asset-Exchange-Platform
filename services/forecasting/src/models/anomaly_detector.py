"""Python implementation placeholder: services/forecasting/src/models/anomaly_detector.py."""
from dataclasses import dataclass
import math


@dataclass(frozen=True)
class AnomalyPoint:
    index: int
    value: float
    z_score: float
    is_anomaly: bool


class AnomalyDetector:

    def __init__(
        self,
        z_threshold: float = 3.0,
    ) -> None:

        if z_threshold <= 0:
            raise ValueError(
                "z_threshold must be positive"
            )

        self.z_threshold = z_threshold

    def detect(
        self,
        values: list[float],
    ) -> list[AnomalyPoint]:

        if not values:
            return []

        mean = sum(values) / len(values)

        variance = (
            sum(
                (value - mean) ** 2
                for value in values
            )
            / len(values)
        )

        std = math.sqrt(variance)

        if std == 0:

            return [
                AnomalyPoint(
                    index=index,
                    value=float(value),
                    z_score=0.0,
                    is_anomaly=False,
                )
                for index, value
                in enumerate(values)
            ]

        points = []

        for index, value in enumerate(values):

            z_score = (
                (value - mean)
                / std
            )

            points.append(
                AnomalyPoint(
                    index=index,
                    value=float(value),
                    z_score=round(
                        z_score,
                        4,
                    ),
                    is_anomaly=(
                        abs(z_score)
                        >= self.z_threshold
                    ),
                )
            )

        return points