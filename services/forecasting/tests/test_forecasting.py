"""Python implementation placeholder: services/forecasting/tests/test_forecasting.py."""
from src.models.demand_forecaster import (
    DemandForecaster,
)


def test_forecaster_returns_requested_horizon():

    model = DemandForecaster(
        window=4
    )

    result = model.predict(
        [
            10,
            12,
            14,
            16,
        ],
        horizon=3,
    )

    assert len(
        result.predictions
    ) == 3

    assert all(
        value >= 0
        for value in result.predictions
    )


def test_forecaster_rejects_empty_history():

    model = DemandForecaster()

    try:

        model.predict(
            [],
            horizon=3,
        )

        assert False, (
            "Expected ValueError"
        )

    except ValueError:
        assert True