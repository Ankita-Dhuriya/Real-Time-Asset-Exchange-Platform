"""Python implementation placeholder: apps/simulator/src/generators/request_generator.py."""
from __future__ import annotations

import random
import uuid
from dataclasses import dataclass

from generators.asset_generator import SimulatedAsset
from generators.user_generator import SimulatedUser


@dataclass(frozen=True)
class SimulatedRequest:
    request_id: str
    method: str
    path: str
    user_id: str
    asset_id: str


class RequestGenerator:
    PATHS = (
        "/health",
        "/users",
        "/assets",
        "/events",
        "/requests",
    )

    def __init__(self, seed: int | None = None) -> None:
        self._random = random.Random(seed)

    def generate(
        self,
        users: list[SimulatedUser],
        assets: list[SimulatedAsset],
    ) -> SimulatedRequest:
        if not users:
            raise ValueError("at least one user is required")

        if not assets:
            raise ValueError("at least one asset is required")

        user = self._random.choice(users)
        asset = self._random.choice(assets)

        return SimulatedRequest(
            request_id=str(uuid.uuid4()),
            method="POST",
            path=self._random.choice(self.PATHS),
            user_id=user.user_id,
            asset_id=asset.asset_id,
        )