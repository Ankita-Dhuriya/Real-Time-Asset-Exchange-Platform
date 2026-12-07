"""Python implementation placeholder: apps/simulator/src/failures/dependency_failure.py."""
from __future__ import annotations

import random
from typing import Callable, TypeVar


T = TypeVar("T")


class DependencyFailureInjector:
    def __init__(
        self,
        failure_probability: float = 0.05,
        seed: int | None = None,
    ) -> None:
        if not 0 <= failure_probability <= 1:
            raise ValueError(
                "failure_probability must be between 0 and 1"
            )

        self.failure_probability = failure_probability
        self._random = random.Random(seed)

    def should_fail(self) -> bool:
        return (
            self._random.random()
            < self.failure_probability
        )

    def execute(
        self,
        operation: Callable[[], T],
    ) -> T:
        if self.should_fail():
            raise RuntimeError(
                "simulated dependency failure"
            )

        return operation()