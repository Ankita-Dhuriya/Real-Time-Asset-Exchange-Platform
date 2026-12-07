"""Python implementation placeholder: apps/simulator/src/failures/duplicate_events.py."""
from __future__ import annotations

import random
from dataclasses import replace
from typing import TypeVar


T = TypeVar("T")


class DuplicateEventInjector:
    def __init__(
        self,
        probability: float = 0.1,
        seed: int | None = None,
    ) -> None:
        if not 0 <= probability <= 1:
            raise ValueError(
                "probability must be between 0 and 1"
            )

        self.probability = probability
        self._random = random.Random(seed)

    def inject(self, events: list[T]) -> list[T]:
        result: list[T] = []

        for event in events:
            result.append(event)

            if self._random.random() < self.probability:
                try:
                    duplicated = replace(event)
                except TypeError:
                    duplicated = event

                result.append(duplicated)

        return result