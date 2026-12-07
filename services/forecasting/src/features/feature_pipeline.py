"""Python implementation placeholder: services/forecasting/src/features/feature_pipeline.py."""
import pandas as pd

from src.features.demand_features import (
    add_demand_features,
    aggregate_demand,
)

from src.features.utilization_features import (
    add_utilization_features,
)


class FeaturePipeline:

    def build_demand_features(
        self,
        events: pd.DataFrame,
        frequency: str = "1h",
        lags: int = 3,
    ) -> pd.DataFrame:

        demand = aggregate_demand(
            events,
            frequency,
        )

        return add_demand_features(
            demand,
            lags=lags,
        )

    def build_utilization_features(
        self,
        frame: pd.DataFrame,
    ) -> pd.DataFrame:

        return add_utilization_features(frame)