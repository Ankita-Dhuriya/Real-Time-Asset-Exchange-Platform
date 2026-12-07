"""Python implementation placeholder: apps/simulator/src/generators/asset_generator.py."""
from __future__ import annotations

import random
import uuid
from dataclasses import dataclass


@dataclass(frozen=True)
class SimulatedAsset:
    asset_id: str
    asset_type: str
    latitude: float
    longitude: float


class AssetGenerator:
    ASSET_TYPES = (
        "vehicle",
        "drone",
        "sensor",
        "device",
    )

    def __init__(self, seed: int | None = None) -> None:
        self._random = random.Random(seed)

    def generate(self, count: int) -> list[SimulatedAsset]:
        if count < 0:
            raise ValueError("count cannot be negative")

        assets: list[SimulatedAsset] = []

        for _ in range(count):
            assets.append(
                SimulatedAsset(
                    asset_id=str(uuid.uuid4()),
                    asset_type=self._random.choice(
                        self.ASSET_TYPES
                    ),
                    latitude=self._random.uniform(-90, 90),
                    longitude=self._random.uniform(-180, 180),
                )
            )

        return assets