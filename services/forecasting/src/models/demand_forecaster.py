"""Python implementation placeholder: services/forecasting/src/models/demand_forecaster.py."""
from dataclasses import dataclass

import numpy as np


@dataclass(frozen=True)
class ForecastResult:
    predictions: list[float]
    method: str


class DemandForecaster:
    """
    Baseline model:
    weighted recent level + recent linear trend.
    """

    def __init__(
        self,
        window: int = 7,
    ) -> None:

        if window < 2:
            raise ValueError(
                "window must be at least 2"
            )

        self.window = window

    def predict(
        self,
        history: list[float],
        horizon: int,
    ) -> ForecastResult:

        if not history:
            raise ValueError(
                "history must not be empty"
            )

        if horizon < 1:
            raise ValueError(
                "horizon must be positive"
            )

        values = np.asarray(
            history,
            dtype=float,
        )

        if np.isnan(values).any():
            raise ValueError(
                "history contains NaN"
            )

        recent = values[
            -self.window:
        ]

        weights = np.arange(
            1,
            len(recent) + 1,
            dtype=float,
        )

        level = float(
            np.average(
                recent,
                weights=weights,
            )
        )

        if len(recent) >= 2:

            x = np.arange(
                len(recent),
                dtype=float,
            )

            slope = float(
                np.polyfit(
                    x,
                    recent,
                    1,
                )[0]
            )

        else:
            slope = 0.0

        predictions = [
            max(
                0.0,
                level + slope * step,
            )
            for step in range(
                1,
                horizon + 1,
            )
        ]

        return ForecastResult(
            predictions=[
                round(value, 4)
                for value in predictions
            ],
            method=(
                "weighted-moving-average-with-trend"
            ),
        )