"""Python implementation placeholder: apps/simulator/src/failures/network_latency.py."""
from __future__ import annotations

import random
import time
from typing import Callable, TypeVar


T = TypeVar("T")


class NetworkLatencyInjector:
    def __init__(
        self,
        min_latency_ms: float = 10,
        max_latency_ms: float = 100,
        seed: int | None = None,
    ) -> None:
        if min_latency_ms < 0:
            raise ValueError(
                "min_latency_ms cannot be negative"
            )

        if max_latency_ms < min_latency_ms:
            raise ValueError(
                "max_latency_ms must be >= min_latency_ms"
            )

        self.min_latency_ms = min_latency_ms
        self.max_latency_ms = max_latency_ms
        self._random = random.Random(seed)

    def delay(self) -> float:
        return self._random.uniform(
            self.min_latency_ms,
            self.max_latency_ms,
        )

    def execute(
        self,
        operation: Callable[[], T],
    ) -> T:
        latency_ms = self.delay()
        time.sleep(latency_ms / 1000)
        return operation()