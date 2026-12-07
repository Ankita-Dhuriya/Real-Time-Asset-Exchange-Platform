"""Python implementation placeholder: apps/simulator/src/traffic/normal_traffic.py."""
from __future__ import annotations

import random


class NormalTraffic:
    """
    Generates approximately constant traffic.

    rate = expected requests per second.
    """

    def __init__(
        self,
        rate: float,
        seed: int | None = None,
    ) -> None:
        if rate <= 0:
            raise ValueError("rate must be > 0")

        self.rate = rate
        self._random = random.Random(seed)

    def requests_for_second(self) -> int:
        base = int(self.rate)
        fractional = self.rate - base

        if self._random.random() < fractional:
            return base + 1

        return base