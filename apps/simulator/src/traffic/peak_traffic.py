"""Python implementation placeholder: apps/simulator/src/traffic/peak_traffic.py."""
from __future__ import annotations

from traffic.normal_traffic import NormalTraffic


class PeakTraffic(NormalTraffic):
    """
    Multiplies normal traffic during a peak period.
    """

    def __init__(
        self,
        base_rate: float,
        multiplier: float = 3.0,
        seed: int | None = None,
    ) -> None:
        if multiplier <= 0:
            raise ValueError("multiplier must be > 0")

        super().__init__(
            rate=base_rate * multiplier,
            seed=seed,
        )

        self.base_rate = base_rate
        self.multiplier = multiplier