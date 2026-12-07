"""Deterministic dependency failure injector for reproducible simulations."""
from __future__ import annotations

import hashlib
import random
from typing import Callable, TypeVar

T = TypeVar("T")


def _derive_seed(base_seed: int | None, stream_name: str) -> int | None:
    if base_seed is None:
        return None
    digest = hashlib.sha256(f"{base_seed}:{stream_name}".encode("utf-8")).digest()
    return int.from_bytes(digest[:8], byteorder="big", signed=False)


class DependencyFailureInjector:
    def __init__(
        self,
        failure_probability: float = 0.05,
        seed: int | None = None,
    ) -> None:
        if not 0 <= failure_probability <= 1:
            raise ValueError("failure_probability must be between 0 and 1")

        self.failure_probability = float(failure_probability)
        self._base_seed = seed
        self._random = random.Random(_derive_seed(seed, "dependency_failure"))

    def reset(self, seed: int | None = None) -> None:
        if seed is not None:
            self._base_seed = seed
        self._random = random.Random(_derive_seed(self._base_seed, "dependency_failure"))

    def should_fail(self) -> bool:
        return self._random.random() < self.failure_probability

    def execute(
        self,
        operation: Callable[[], T],
    ) -> T:
        if self.should_fail():
            raise RuntimeError("simulated dependency failure")

        return operation()