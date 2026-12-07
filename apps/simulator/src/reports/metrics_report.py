"""Python implementation placeholder: apps/simulator/src/reports/metrics_report.py."""
from __future__ import annotations

from dataclasses import dataclass
from statistics import mean
from typing import Iterable

from client import RequestResult


@dataclass(frozen=True)
class MetricsReport:
    total_requests: int
    successful_requests: int
    failed_requests: int
    success_rate: float
    average_latency_ms: float
    min_latency_ms: float
    max_latency_ms: float


def build_report(
    results: Iterable[RequestResult],
) -> MetricsReport:
    items = list(results)

    if not items:
        return MetricsReport(
            total_requests=0,
            successful_requests=0,
            failed_requests=0,
            success_rate=0.0,
            average_latency_ms=0.0,
            min_latency_ms=0.0,
            max_latency_ms=0.0,
        )

    latencies = [item.latency_ms for item in items]
    successful = sum(
        1 for item in items if item.success
    )

    total = len(items)

    return MetricsReport(
        total_requests=total,
        successful_requests=successful,
        failed_requests=total - successful,
        success_rate=successful / total,
        average_latency_ms=mean(latencies),
        min_latency_ms=min(latencies),
        max_latency_ms=max(latencies),
    )