"""Tests for anomaly detection score validation and downstream safety."""
from __future__ import annotations

import math
import pytest

from src.inference.anomaly_service import AnomalyService
from src.models.anomaly_detector import AnomalyDetector
from src.schemas.prediction import AnomalyRequest


def test_constant_series_has_no_anomalies():
    detector = AnomalyDetector(z_threshold=2.0)

    result = detector.detect([5, 5, 5, 5])

    assert not any(point.is_anomaly for point in result)
    assert all(math.isfinite(point.z_score) for point in result)


def test_outlier_can_be_detected():
    detector = AnomalyDetector(z_threshold=1.5)

    result = detector.detect([10, 10, 10, 10, 50])

    assert result[-1].is_anomaly
    assert math.isfinite(result[-1].z_score)


def test_non_finite_values_produce_safe_finite_scores():
    detector = AnomalyDetector(z_threshold=2.0)

    result = detector.detect([10.0, float("nan"), float("inf"), 10.0])

    assert len(result) == 4
    assert all(math.isfinite(point.z_score) for point in result)
    assert all(math.isfinite(point.value) for point in result)
    assert not result[1].is_anomaly
    assert not result[2].is_anomaly


def test_service_and_schema_reject_non_finite_request_values():
    with pytest.raises(ValueError):
        AnomalyRequest(asset_id="asset-1", values=[1.0, float("nan")])

    service = AnomalyService(detector=AnomalyDetector(z_threshold=2.0))
    valid_request = AnomalyRequest(asset_id="asset-1", values=[10.0, 10.0, 10.0, 10.0])
    response = service.detect(valid_request)

    assert response.asset_id == "asset-1"
    assert response.anomaly_count == 0
    assert len(response.points) == 4