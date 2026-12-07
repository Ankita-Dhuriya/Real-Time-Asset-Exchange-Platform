"""Python implementation placeholder: services/forecasting/tests/test_features.py."""
import pandas as pd

from src.features.demand_features import (
    add_demand_features,
)

from src.features.utilization_features import (
    calculate_utilization,
)


def test_demand_features_create_lags_and_rolling_values():

    frame = pd.DataFrame(
        {
            "timestamp": pd.date_range(
                "2026-01-01",
                periods=4,
                freq="h",
            ),
            "demand": [
                10,
                12,
                14,
                16,
            ],
        }
    )

    result = add_demand_features(
        frame,
        lags=2,
    )

    assert "lag_1" in result.columns
    assert "lag_2" in result.columns
    assert (
        "rolling_mean_3"
        in result.columns
    )

    assert (
        result.iloc[-1]["rolling_mean_3"]
        == 14
    )


def test_utilization_handles_zero_capacity():

    reserved = pd.Series(
        [0, 5, 2]
    )

    capacity = pd.Series(
        [0, 10, 4]
    )

    result = calculate_utilization(
        reserved,
        capacity,
    )

    assert result.tolist() == [
        0.0,
        0.5,
        0.5,
    ]