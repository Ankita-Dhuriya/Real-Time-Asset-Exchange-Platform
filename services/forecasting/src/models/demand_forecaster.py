"""Demand forecaster with validation, missing/outlier sanitization, and sparse-data fallbacks."""
from __future__ import annotations

from dataclasses import dataclass

import numpy as np


@dataclass(frozen=True)
class ForecastResult:
    predictions: list[float]
    method: str


class DemandForecaster:
    """
    Baseline forecaster:
    weighted recent level + damped recent linear trend, with safe fallbacks
    when observations are sparse or noisy.
    """

    def __init__(
        self,
        window: int = 7,
        min_observations_for_trend: int = 3,
        max_slope_ratio: float = 0.5,
    ) -> None:
        if window < 2:
            raise ValueError("window must be at least 2")
        if min_observations_for_trend < 2:
            raise ValueError("min_observations_for_trend must be at least 2")
        if max_slope_ratio < 0.0:
            raise ValueError("max_slope_ratio must be non-negative")

        self.window = window
        self.min_observations_for_trend = min_observations_for_trend
        self.max_slope_ratio = max_slope_ratio

    def predict(
        self,
        history: list[float],
        horizon: int,
    ) -> ForecastResult:
        if not history:
            raise ValueError("history must not be empty")
        if horizon < 1:
            raise ValueError("horizon must be positive")

        raw_values = np.asarray(history, dtype=float)
        finite_mask = np.isfinite(raw_values)
        if not finite_mask.any():
            raise ValueError("history must contain at least one finite value")

        valid_values = np.maximum(raw_values[finite_mask], 0.0)
        recent = valid_values[-self.window :]

        weights = np.arange(1, len(recent) + 1, dtype=float)
        level = float(np.average(recent, weights=weights))

        # Sparse observation fallback: avoid fitting a noisy slope on very few points.
        if len(recent) < self.min_observations_for_trend:
            predictions = [max(0.0, level) for _ in range(horizon)]
            return ForecastResult(
                predictions=[round(value, 4) for value in predictions],
                method="sparse-history-level-fallback",
            )

        x = np.arange(len(recent), dtype=float)
        raw_slope = float(np.polyfit(x, recent, 1)[0])

        # Clamp extreme trend extrapolation relative to the baseline level.
        max_abs_slope = max(level * self.max_slope_ratio, 1.0)
        slope = float(np.clip(raw_slope, -max_abs_slope, max_abs_slope))

        predictions = [
            max(0.0, level + slope * step)
            for step in range(1, horizon + 1)
        ]

        method = (
            "weighted-moving-average-with-trend"
            if len(valid_values) == len(raw_values)
            else "weighted-moving-average-with-imputed-fallback"
        )

        return ForecastResult(
            predictions=[round(value, 4) for value in predictions],
            method=method,
        )