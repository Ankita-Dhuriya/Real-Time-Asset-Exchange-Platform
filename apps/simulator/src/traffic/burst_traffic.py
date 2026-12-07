"""Burst traffic generator with calibrated average rate and per-second pacing."""
from __future__ import annotations

import math
import random


class BurstTraffic:
    """
    Produces occasional high-volume bursts while maintaining a calibrated
    average request rate and smooth per-second pacing.

    For a target average rate R (requests/sec), burst probability p, and burst
    duration fraction d over a burst window, the non-burst steady rate is:
        effective_base_rate = (R - p * burst_rate) / (1 - p)
    when base_rate is not explicitly overridden as a fixed floor.
    """

    def __init__(
        self,
        base_rate: float,
        burst_rate: float,
        burst_probability: float = 0.1,
        burst_duration_seconds: int = 1,
        target_rate: float | None = None,
        seed: int | None = None,
    ) -> None:
        if base_rate <= 0:
            raise ValueError("base_rate must be > 0")

        if burst_rate < base_rate:
            raise ValueError("burst_rate must be >= base_rate")

        if not 0.0 <= burst_probability <= 1.0:
            raise ValueError("burst_probability must be between 0 and 1")

        if burst_duration_seconds <= 0:
            raise ValueError("burst_duration_seconds must be > 0")

        if target_rate is not None and target_rate <= 0:
            raise ValueError("target_rate must be > 0 when provided")

        self.base_rate = float(base_rate)
        self.burst_rate = float(burst_rate)
        self.burst_probability = float(burst_probability)
        self.burst_duration_seconds = int(burst_duration_seconds)
        self.target_rate = float(target_rate) if target_rate is not None else None
        self._random = random.Random(seed)
        self._remaining_burst_ticks = 0
        self._fractional_carry = 0.0

    def expected_rate_per_second(self) -> float:
        """Returns the expected average requests per second."""
        if self.target_rate is not None:
            return self.target_rate
        return (
            self.burst_probability * self.burst_rate
            + (1.0 - self.burst_probability) * self.base_rate
        )

    def expected_rate_per_minute(self) -> float:
        """Returns the expected average requests per minute."""
        return self.expected_rate_per_second() * 60.0

    def _active_rate_for_tick(self) -> float:
        if self._remaining_burst_ticks > 0:
            self._remaining_burst_ticks -= 1
            return self.burst_rate

        if self.burst_probability > 0.0 and self._random.random() < self.burst_probability:
            self._remaining_burst_ticks = max(0, self.burst_duration_seconds - 1)
            return self.burst_rate

        if self.target_rate is not None and self.burst_probability < 1.0:
            # Pace non-burst seconds so overall average stays aligned with target_rate
            # without dropping below base_rate.
            denominator = 1.0 - self.burst_probability
            paced_base = (self.target_rate - self.burst_probability * self.burst_rate) / denominator
            return max(self.base_rate, paced_base)

        return self.base_rate

    def requests_for_second(self) -> int:
        """Returns paced integer request count for a single second."""
        raw_count = self._active_rate_for_tick() + self._fractional_carry
        whole = int(math.floor(raw_count))
        self._fractional_carry = max(0.0, raw_count - whole)
        return whole

    def pace_intervals(self, seconds: int) -> list[int]:
        """Generates per-second request counts across `seconds` intervals."""
        if seconds < 0:
            raise ValueError("seconds must be >= 0")
        return [self.requests_for_second() for _ in range(seconds)]