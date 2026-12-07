"""Python implementation placeholder: services/forecasting/src/ingestion/event_consumer.py."""
from dataclasses import dataclass
from datetime import datetime, timezone
from typing import Any


@dataclass(frozen=True)
class ExchangeEvent:
    event_id: str
    event_type: str
    asset_id: str
    timestamp: datetime
    quantity: float = 1.0


class EventConsumer:
    """
    Adapter boundary for Kafka/PubSub/etc.

    The implementation is intentionally in-memory
    for the portfolio project.
    """

    def __init__(self) -> None:
        self._events: list[ExchangeEvent] = []
        self._processed_ids: set[str] = set()

    def consume(
        self,
        payload: dict[str, Any],
    ) -> ExchangeEvent | None:

        event_id = str(payload["event_id"])

        if event_id in self._processed_ids:
            return None

        timestamp = payload.get("timestamp")

        if isinstance(timestamp, str):
            timestamp = datetime.fromisoformat(
                timestamp.replace("Z", "+00:00")
            )

        elif timestamp is None:
            timestamp = datetime.now(timezone.utc)

        event = ExchangeEvent(
            event_id=event_id,
            event_type=str(
                payload["event_type"]
            ),
            asset_id=str(
                payload["asset_id"]
            ),
            timestamp=timestamp,
            quantity=float(
                payload.get("quantity", 1.0)
            ),
        )

        self._processed_ids.add(event_id)
        self._events.append(event)

        return event

    def events(self) -> list[ExchangeEvent]:
        return list(self._events)