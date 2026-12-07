"""Python implementation placeholder: services/forecasting/tests/test_anomaly_detection.py."""
from src.models.anomaly_detector import (
    AnomalyDetector,
)


def test_constant_series_has_no_anomalies():

    detector = AnomalyDetector(
        z_threshold=2.0
    )

    result = detector.detect(
        [
            5,
            5,
            5,
            5,
        ]
    )

    assert not any(
        point.is_anomaly
        for point in result
    )


def test_outlier_can_be_detected():

    detector = AnomalyDetector(
        z_threshold=1.5
    )

    result = detector.detect(
        [
            10,
            10,
            10,
            10,
            50,
        ]
    )

    assert result[-1].is_anomaly