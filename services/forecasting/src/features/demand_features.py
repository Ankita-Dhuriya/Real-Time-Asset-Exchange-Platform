"""Demand aggregation and feature engineering with validation, outlier handling, and sparse guards."""
from __future__ import annotations

import numpy as np
import pandas as pd


def clip_demand_outliers(
    series: pd.Series,
    iqr_multiplier: float = 3.0,
    min_observations: int = 4,
) -> pd.Series:
    """Clips extreme high demand outliers using IQR bounds when enough observations exist."""
    if iqr_multiplier <= 0:
        raise ValueError("iqr_multiplier must be positive")
    if min_observations < 1:
        raise ValueError("min_observations must be at least 1")

    cleaned = pd.to_numeric(series, errors="coerce").astype(float)
    valid = cleaned.dropna()
    if len(valid) < min_observations:
        return cleaned

    q1 = float(valid.quantile(0.25))
    q3 = float(valid.quantile(0.75))
    iqr = q3 - q1
    if iqr <= 0.0:
        return cleaned

    upper_bound = q3 + iqr_multiplier * iqr
    lower_bound = max(0.0, q1 - iqr_multiplier * iqr)
    return cleaned.clip(lower=lower_bound, upper=upper_bound)


def aggregate_demand(
    events: pd.DataFrame,
    frequency: str = "1h",
    fill_missing: float = 0.0,
    iqr_multiplier: float | None = 3.0,
) -> pd.DataFrame:
    if not frequency or not frequency.strip():
        raise ValueError("frequency must not be blank")
    if fill_missing < 0:
        raise ValueError("fill_missing must be non-negative")

    if events.empty:
        return pd.DataFrame(columns=["timestamp", "demand"])

    required = {"timestamp", "quantity"}
    missing = required - set(events.columns)
    if missing:
        raise ValueError(f"Missing columns: {sorted(missing)}")

    frame = events.copy()
    frame["timestamp"] = pd.to_datetime(frame["timestamp"], utc=True, errors="coerce")
    frame["quantity"] = pd.to_numeric(frame["quantity"], errors="coerce")
    frame["quantity"] = frame["quantity"].replace([np.inf, -np.inf], np.nan)
    frame = frame.dropna(subset=["timestamp", "quantity"])

    if frame.empty:
        return pd.DataFrame(columns=["timestamp", "demand"])

    frame["quantity"] = frame["quantity"].clip(lower=0.0)
    if iqr_multiplier is not None:
        frame["quantity"] = clip_demand_outliers(
            frame["quantity"],
            iqr_multiplier=iqr_multiplier,
        )

    result = (
        frame.set_index("timestamp")["quantity"]
        .resample(frequency)
        .sum(min_count=1)
    )

    if fill_missing is not None:
        result = result.fillna(float(fill_missing))

    return result.rename("demand").reset_index()


def add_demand_features(
    frame: pd.DataFrame,
    lags: int = 3,
    sparse_threshold: int = 3,
    outlier_iqr_multiplier: float | None = None,
) -> pd.DataFrame:
    if lags < 0:
        raise ValueError("lags must be non-negative")
    if sparse_threshold < 1:
        raise ValueError("sparse_threshold must be at least 1")
    if "demand" not in frame.columns:
        raise ValueError("frame must contain demand")

    result = frame.copy()
    if result.empty:
        for lag in range(1, lags + 1):
            result[f"lag_{lag}"] = pd.Series(dtype=float)
        result["rolling_mean_3"] = pd.Series(dtype=float)
        result["rolling_std_3"] = pd.Series(dtype=float)
        result["trend"] = pd.Series(dtype=float)
        result["is_sparse"] = pd.Series(dtype=bool)
        return result

    raw_demand = pd.to_numeric(result["demand"], errors="coerce").astype(float)
    raw_demand = raw_demand.replace([np.inf, -np.inf], np.nan)
    fallback_level = float(raw_demand.dropna().median()) if not raw_demand.dropna().empty else 0.0
    demand = raw_demand.fillna(fallback_level).clip(lower=0.0)

    if outlier_iqr_multiplier is not None:
        demand = clip_demand_outliers(demand, iqr_multiplier=outlier_iqr_multiplier)

    result["demand"] = demand

    for lag in range(1, lags + 1):
        # For sparse/early rows where lag history is missing, fall back to the first observed demand.
        shifted = result["demand"].shift(lag)
        result[f"lag_{lag}"] = shifted.fillna(result["demand"].iloc[0])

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

    values = result["demand"].to_numpy(dtype=float)
    if len(values) < sparse_threshold or len(values) <= 1:
        result["trend"] = 0.0
    else:
        result["trend"] = np.gradient(values)

    result["is_sparse"] = len(values) < sparse_threshold
    return result