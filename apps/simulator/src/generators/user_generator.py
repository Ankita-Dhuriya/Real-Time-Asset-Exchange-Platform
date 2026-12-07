"""Python implementation placeholder: apps/simulator/src/generators/user_generator.py."""
from __future__ import annotations

import random
import uuid
from dataclasses import dataclass


@dataclass(frozen=True)
class SimulatedUser:
    user_id: str
    name: str
    region: str


class UserGenerator:
    REGIONS = (
        "us-east",
        "us-west",
        "eu-west",
        "ap-south",
        "ap-southeast",
    )

    def __init__(self, seed: int | None = None) -> None:
        self._random = random.Random(seed)

    def generate(self, count: int) -> list[SimulatedUser]:
        if count < 0:
            raise ValueError("count cannot be negative")

        users: list[SimulatedUser] = []

        for index in range(count):
            users.append(
                SimulatedUser(
                    user_id=str(uuid.uuid4()),
                    name=f"sim-user-{index + 1}",
                    region=self._random.choice(self.REGIONS),
                )
            )

        return users