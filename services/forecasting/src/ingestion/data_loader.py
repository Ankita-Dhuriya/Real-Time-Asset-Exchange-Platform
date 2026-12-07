"""Python implementation placeholder: services/forecasting/src/ingestion/data_loader.py."""
from collections.abc import Iterable

import pandas as pd

from src.ingestion.event_consumer import ExchangeEvent


def events_to_frame(
    events: Iterable[ExchangeEvent],
) -> pd.DataFrame:

    rows = [
        {
            "event_id": event.event_id,
            "event_type": event.event_type,
            "asset_id": event.asset_id,
            "timestamp": event.timestamp,
            "quantity": event.quantity,
        }
        for event in events
    ]

    if not rows:
        return pd.DataFrame(
            columns=[
                "event_id",
                "event_type",
                "asset_id",
                "timestamp",
                "quantity",
            ]
        )

    frame = pd.DataFrame(rows)

    frame["timestamp"] = pd.to_datetime(
        frame["timestamp"],
        utc=True,
    )

    frame["quantity"] = frame["quantity"].astype(float)

    return (
        frame
        .sort_values("timestamp")
        .reset_index(drop=True)
    )


def load_csv(path: str) -> pd.DataFrame:

    frame = pd.read_csv(
        path,
        parse_dates=["timestamp"],
    )

    frame["timestamp"] = pd.to_datetime(
        frame["timestamp"],
        utc=True,
    )

    return (
        frame
        .sort_values("timestamp")
        .reset_index(drop=True)
    )