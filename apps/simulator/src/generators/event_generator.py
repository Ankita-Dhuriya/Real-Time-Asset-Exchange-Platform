"""Python implementation placeholder: apps/simulator/src/generators/event_generator.py."""
from __future__ import annotations

import random
import time
import uuid
from dataclasses import dataclass

from generators.asset_generator import SimulatedAsset


@dataclass(frozen=True)
class SimulatedEvent:
    event_id: str
    event_type: str
    asset_id: str
    timestamp: float
    sequence: int


class EventGenerator:
    EVENT_TYPES = (
        "created",
        "updated",
        "location_changed",
        "status_changed",
        "deleted",
    )

    def __init__(self, seed: int | None = None) -> None:
        self._random = random.Random(seed)

    def generate(
        self,
        asset: SimulatedAsset,
        sequence: int,
    ) -> SimulatedEvent:
        return SimulatedEvent(
            event_id=str(uuid.uuid4()),
            event_type=self._random.choice(self.EVENT_TYPES),
            asset_id=asset.asset_id,
            timestamp=time.time(),
            sequence=sequence,
        )

    def generate_batch(
        self,
        assets: list[SimulatedAsset],
        count: int,
    ) -> list[SimulatedEvent]:
        if count < 0:
            raise ValueError("count cannot be negative")

        if not assets and count > 0:
            raise ValueError("assets are required")

        return [
            self.generate(
                asset=self._random.choice(assets),
                sequence=index,
            )
            for index in range(count)
        ]