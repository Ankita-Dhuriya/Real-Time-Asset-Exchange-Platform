"""Tests for traffic generators including burst rate calibration and pacing."""
from traffic.burst_traffic import BurstTraffic
from traffic.normal_traffic import NormalTraffic
from traffic.peak_traffic import PeakTraffic


def test_normal_traffic() -> None:
    traffic = NormalTraffic(
        rate=10,
        seed=1,
    )

    assert traffic.requests_for_second() == 10


def test_fractional_normal_traffic() -> None:
    traffic = NormalTraffic(
        rate=10.5,
        seed=1,
    )

    value = traffic.requests_for_second()

    assert value in (10, 11)


def test_peak_traffic() -> None:
    traffic = PeakTraffic(
        base_rate=10,
        multiplier=3,
        seed=1,
    )

    assert traffic.requests_for_second() == 30


def test_burst_traffic_without_burst() -> None:
    traffic = BurstTraffic(
        base_rate=10,
        burst_rate=100,
        burst_probability=0,
        seed=1,
    )

    assert traffic.requests_for_second() == 10


def test_burst_traffic_always_burst() -> None:
    traffic = BurstTraffic(
        base_rate=10,
        burst_rate=100,
        burst_probability=1,
        seed=1,
    )

    assert traffic.requests_for_second() == 100


def test_burst_traffic_paces_to_target_minute_rate() -> None:
    # Target 10,000 requests/min (~166.67/sec) instead of over-shooting to 12,500/min.
    traffic = BurstTraffic(
        base_rate=100.0,
        burst_rate=250.0,
        burst_probability=0.2,
        target_rate=10_000.0 / 60.0,
        seed=42,
    )

    per_minute = sum(traffic.pace_intervals(60))

    assert abs(per_minute - 10_000) <= 5