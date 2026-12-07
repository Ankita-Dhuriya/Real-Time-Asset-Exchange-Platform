"""Python implementation placeholder: apps/simulator/src/client.py."""
from __future__ import annotations

import time
from dataclasses import dataclass

import httpx

from generators.request_generator import SimulatedRequest


@dataclass(frozen=True)
class RequestResult:
    request_id: str
    status_code: int | None
    latency_ms: float
    success: bool
    error: str | None = None


class SimulatorClient:
    def __init__(
        self,
        base_url: str,
        timeout_seconds: float = 5.0,
    ) -> None:
        self.base_url = base_url.rstrip("/")
        self.timeout_seconds = timeout_seconds

    def send(
        self,
        request: SimulatedRequest,
    ) -> RequestResult:
        started = time.perf_counter()

        try:
            with httpx.Client(
                base_url=self.base_url,
                timeout=self.timeout_seconds,
            ) as client:
                response = client.request(
                    request.method,
                    request.path,
                    json={
                        "request_id": request.request_id,
                        "user_id": request.user_id,
                        "asset_id": request.asset_id,
                    },
                )

            latency_ms = (
                time.perf_counter() - started
            ) * 1000

            return RequestResult(
                request_id=request.request_id,
                status_code=response.status_code,
                latency_ms=latency_ms,
                success=200 <= response.status_code < 400,
            )

        except Exception as exc:
            latency_ms = (
                time.perf_counter() - started
            ) * 1000

            return RequestResult(
                request_id=request.request_id,
                status_code=None,
                latency_ms=latency_ms,
                success=False,
                error=str(exc),
            )