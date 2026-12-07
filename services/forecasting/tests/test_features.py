"""Tests for demand feature engineering, sparse observations, outliers, and forecasting."""
import pandas as pd
import pytest

from src.features.demand_features import (
    add_demand_features,
    aggregate_demand,
    clip_demand_outliers,
)
from src.features.feature_pipeline import FeaturePipeline
from src.features.utilization_features import calculate_utilization
from src.models.demand_forecaster import DemandForecaster


def test_demand_features_create_lags_and_rolling_values():
    frame = pd.DataFrame(
        {
            "timestamp": pd.date_range(
                "2026-01-01",
                periods=4,
                freq="h",
            ),
            "demand": [10, 12, 14, 16],
        }
    )

    result = add_demand_features(frame, lags=2)

    assert "lag_1" in result.columns
    assert "lag_2" in result.columns
    assert "rolling_mean_3" in result.columns
    assert result.iloc[-1]["rolling_mean_3"] == 14


def test_sparse_single_observation_uses_safe_defaults():
    frame = pd.DataFrame(
        {
            "timestamp": pd.to_datetime(["2026-01-01T00:00:00Z"]),
            "demand": [25.0],
        }
    )

    result = add_demand_features(frame, lags=2, sparse_threshold=3)

    assert len(result) == 1
    assert bool(result.iloc[0]["is_sparse"]) is True
    assert result.iloc[0]["trend"] == 0.0
    assert result.iloc[0]["lag_1"] == 25.0
    assert result.iloc[0]["lag_2"] == 25.0


def test_outlier_clipping_and_empty_events_fallback():
    empty_agg = aggregate_demand(pd.DataFrame(columns=["timestamp", "quantity"]))
    assert empty_agg.empty

    pipeline = FeaturePipeline(sparse_threshold=3, default_fill_value=5.0)
    fallback_df = pipeline.build_demand_features(pd.DataFrame(columns=["timestamp", "quantity"]))
    assert bool(fallback_df.iloc[0]["is_fallback"]) is True
    assert fallback_df.iloc[0]["demand"] == 5.0

    clipped = clip_demand_outliers(pd.Series([10.0, 11.0, 12.0, 10.5, 500.0]))
    assert clipped.iloc[-1] < 500.0


def test_forecaster_sparse_history_and_nan_fallback():
    forecaster = DemandForecaster(window=5, min_observations_for_trend=3)

    sparse_result = forecaster.predict([12.0], horizon=2)
    assert sparse_result.method == "sparse-history-level-fallback"
    assert sparse_result.predictions == [12.0, 12.0]

    nan_result = forecaster.predict([10.0, float("nan"), 10.0, 10.0], horizon=2)
    assert nan_result.method == "weighted-moving-average-with-imputed-fallback"
    assert len(nan_result.predictions) == 2

    with pytest.raises(ValueError):
        forecaster.predict([], horizon=2)


def test_utilization_handles_zero_capacity():
    reserved = pd.Series([0, 5, 2])
    capacity = pd.Series([0, 10, 4])

    result = calculate_utilization(reserved, capacity)

    assert result.tolist() == [0.0, 0.5, 0.5]