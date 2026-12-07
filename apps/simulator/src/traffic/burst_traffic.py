"""Python implementation placeholder: apps/simulator/src/traffic/burst_traffic.py."""
from __future__ import annotations

import random


class BurstTraffic:
    """
    Produces occasional high-volume bursts.
    """

    def __init__(
        self,
        base_rate: float,
        burst_rate: float,
        burst_probability: float = 0.1,
        seed: int | None = None,
    ) -> None:
        if base_rate <= 0:
            raise ValueError("base_rate must be > 0")

        if burst_rate < base_rate:
            raise ValueError(
                "burst_rate must be >= base_rate"
            )

        if not 0 <= burst_probability <= 1:
            raise ValueError(
                "burst_probability must be between 0 and 1"
            )

        self.base_rate = base_rate
        self.burst_rate = burst_rate
        self.burst_probability = burst_probability
        self._random = random.Random(seed)

    def requests_for_second(self) -> int:
        if self._random.random() < self.burst_probability:
            return int(self.burst_rate)

        return int(self.base_rate)