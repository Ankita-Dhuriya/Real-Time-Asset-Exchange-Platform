"""Tests for deterministic failure injection scenarios."""
from dataclasses import dataclass

import pytest

from failures.database_failure import (
    DatabaseFailureInjector,
)
from failures.dependency_failure import (
    DependencyFailureInjector,
)
from failures.duplicate_events import (
    DuplicateEventInjector,
)
from failures.network_latency import (
    NetworkLatencyInjector,
)


@dataclass(frozen=True)
class Event:
    event_id: str


def test_duplicate_event_injection() -> None:
    events = [
        Event("1"),
        Event("2"),
    ]

    injector = DuplicateEventInjector(
        probability=1,
        seed=1,
    )

    result = injector.inject(events)

    assert len(result) == 4
    assert result[0].event_id == "1"
    assert result[1].event_id == "1"


def test_no_duplicate_events() -> None:
    events = [
        Event("1"),
        Event("2"),
    ]

    injector = DuplicateEventInjector(
        probability=0,
        seed=1,
    )

    result = injector.inject(events)

    assert result == events


def test_network_latency_range() -> None:
    injector = NetworkLatencyInjector(
        min_latency_ms=10,
        max_latency_ms=20,
        seed=1,
    )

    for _ in range(100):
        value = injector.delay()
        assert 10 <= value <= 20


def test_dependency_failure_always_fails() -> None:
    injector = DependencyFailureInjector(
        failure_probability=1,
        seed=1,
    )

    with pytest.raises(RuntimeError):
        injector.execute(lambda: "success")


def test_dependency_failure_never_fails() -> None:
    injector = DependencyFailureInjector(
        failure_probability=0,
        seed=1,
    )

    assert injector.execute(lambda: "success") == "success"


def test_dependency_failure_reproducible_with_seed_and_reset() -> None:
    first = DependencyFailureInjector(failure_probability=0.5, seed=42)
    second = DependencyFailureInjector(failure_probability=0.5, seed=42)

    seq_first = [first.should_fail() for _ in range(25)]
    seq_second = [second.should_fail() for _ in range(25)]
    assert seq_first == seq_second

    first.reset()
    seq_after_reset = [first.should_fail() for _ in range(25)]
    assert seq_after_reset == seq_first


def test_database_failure_always_fails() -> None:
    injector = DatabaseFailureInjector(
        failure_probability=1,
        seed=1,
    )

    with pytest.raises(RuntimeError):
        injector.execute(lambda: "success")


def test_database_failure_never_fails() -> None:
    injector = DatabaseFailureInjector(
        failure_probability=0,
        seed=1,
    )

    assert injector.execute(lambda: "success") == "success"


def test_database_failure_reproducible_with_seed_and_reset() -> None:
    first = DatabaseFailureInjector(failure_probability=0.5, seed=99)
    second = DatabaseFailureInjector(failure_probability=0.5, seed=99)

    seq_first = [first.should_fail() for _ in range(25)]
    seq_second = [second.should_fail() for _ in range(25)]
    assert seq_first == seq_second

    first.reset()
    seq_after_reset = [first.should_fail() for _ in range(25)]
    assert seq_after_reset == seq_first