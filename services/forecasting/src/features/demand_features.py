"""Python implementation placeholder: services/forecasting/src/features/demand_features.py."""
import numpy as np
import pandas as pd


def aggregate_demand(
    events: pd.DataFrame,
    frequency: str = "1h",
) -> pd.DataFrame:

    if events.empty:
        return pd.DataFrame(
            columns=[
                "timestamp",
                "demand",
            ]
        )

    required = {
        "timestamp",
        "quantity",
    }

    missing = required - set(events.columns)

    if missing:
        raise ValueError(
            f"Missing columns: {sorted(missing)}"
        )

    frame = events.copy()

    frame["timestamp"] = pd.to_datetime(
        frame["timestamp"],
        utc=True,
    )

    frame["quantity"] = frame[
        "quantity"
    ].astype(float)

    result = (
        frame
        .set_index("timestamp")["quantity"]
        .resample(frequency)
        .sum()
        .rename("demand")
        .reset_index()
    )

    return result


def add_demand_features(
    frame: pd.DataFrame,
    lags: int = 3,
) -> pd.DataFrame:

    if "demand" not in frame.columns:
        raise ValueError(
            "frame must contain demand"
        )

    result = frame.copy()

    result["demand"] = result[
        "demand"
    ].astype(float)

    for lag in range(1, lags + 1):
        result[f"lag_{lag}"] = (
            result["demand"].shift(lag)
        )

    result["rolling_mean_3"] = (
        result["demand"]
        .rolling(3, min_periods=1)
        .mean()
    )

    result["rolling_std_3"] = (
        result["demand"]
        .rolling(3, min_periods=1)
        .std()
        .fillna(0.0)
    )

    if len(result) > 1:
        result["trend"] = np.gradient(
            result["demand"].to_numpy()
        )
    else:
        result["trend"] = 0.0

    return result