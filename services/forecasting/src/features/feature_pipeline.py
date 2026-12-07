"""Feature pipeline orchestrating demand and utilization features with sparse/missing guards."""
from __future__ import annotations

import pandas as pd

from src.features.demand_features import (
    add_demand_features,
    aggregate_demand,
)
from src.features.utilization_features import (
    add_utilization_features,
)


class FeaturePipeline:

    def __init__(
        self,
        sparse_threshold: int = 3,
        default_fill_value: float = 0.0,
        outlier_iqr_multiplier: float | None = 3.0,
    ) -> None:
        if sparse_threshold < 1:
            raise ValueError("sparse_threshold must be at least 1")
        if default_fill_value < 0:
            raise ValueError("default_fill_value must be non-negative")

        self.sparse_threshold = sparse_threshold
        self.default_fill_value = float(default_fill_value)
        self.outlier_iqr_multiplier = outlier_iqr_multiplier

    def build_demand_features(
        self,
        events: pd.DataFrame,
        frequency: str = "1h",
        lags: int = 3,
    ) -> pd.DataFrame:
        if lags < 0:
            raise ValueError("lags must be non-negative")

        demand = aggregate_demand(
            events=events,
            frequency=frequency,
            fill_missing=self.default_fill_value,
            iqr_multiplier=self.outlier_iqr_multiplier,
        )

        if demand.empty:
            fallback = pd.DataFrame(
                {
                    "timestamp": [pd.Timestamp.now(tz="UTC")],
                    "demand": [self.default_fill_value],
                }
            )
            features = add_demand_features(
                fallback,
                lags=lags,
                sparse_threshold=self.sparse_threshold,
            )
            features["is_fallback"] = True
            return features

        features = add_demand_features(
            frame=demand,
            lags=lags,
            sparse_threshold=self.sparse_threshold,
        )
        features["is_fallback"] = False
        return features

    def build_utilization_features(
        self,
        frame: pd.DataFrame,
    ) -> pd.DataFrame:
        if frame.empty:
            return frame.copy()

        return add_utilization_features(frame)