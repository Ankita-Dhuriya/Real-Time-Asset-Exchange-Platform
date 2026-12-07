"""Python implementation placeholder: services/forecasting/src/features/utilization_features.py."""
import pandas as pd


def calculate_utilization(
    reserved: pd.Series,
    capacity: pd.Series,
) -> pd.Series:

    reserved = reserved.astype(float)
    capacity = capacity.astype(float)

    if (capacity < 0).any():
        raise ValueError(
            "capacity cannot be negative"
        )

    if (reserved < 0).any():
        raise ValueError(
            "reserved cannot be negative"
        )

    safe_capacity = capacity.replace(0, pd.NA)

    return (
        reserved
        .div(safe_capacity)
        .fillna(0.0)
        .clip(lower=0.0)
    )


def add_utilization_features(
    frame: pd.DataFrame,
) -> pd.DataFrame:

    required = {
        "reserved",
        "capacity",
    }

    missing = required - set(frame.columns)

    if missing:
        raise ValueError(
            f"Missing columns: {sorted(missing)}"
        )

    result = frame.copy()

    result["utilization"] = (
        calculate_utilization(
            result["reserved"],
            result["capacity"],
        )
    )

    result["utilization_rolling_mean"] = (
        result["utilization"]
        .rolling(3, min_periods=1)
        .mean()
    )

    return result