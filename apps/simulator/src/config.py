"""Python implementation placeholder: apps/simulator/src/config.py."""
from __future__ import annotations

import os
from dataclasses import dataclass


def _env_int(name: str, default: int) -> int:
    value = os.getenv(name)

    if value is None:
        return default

    try:
        return int(value)
    except ValueError as exc:
        raise ValueError(f"{name} must be an integer") from exc


def _env_float(name: str, default: float) -> float:
    value = os.getenv(name)

    if value is None:
        return default

    try:
        return float(value)
    except ValueError as exc:
        raise ValueError(f"{name} must be a number") from exc


@dataclass(frozen=True)
class SimulatorConfig:
    base_url: str = "http://localhost:8000"
    duration_seconds: int = 10
    request_rate: float = 5.0
    users: int = 100
    assets: int = 50
    seed: int = 42
    timeout_seconds: float = 5.0

    @classmethod
    def from_env(cls) -> "SimulatorConfig":
        return cls(
            base_url=os.getenv(
                "SIMULATOR_BASE_URL",
                "http://localhost:8000",
            ),
            duration_seconds=_env_int(
                "SIMULATOR_DURATION_SECONDS",
                10,
            ),
            request_rate=_env_float(
                "SIMULATOR_REQUEST_RATE",
                5.0,
            ),
            users=_env_int(
                "SIMULATOR_USERS",
                100,
            ),
            assets=_env_int(
                "SIMULATOR_ASSETS",
                50,
            ),
            seed=_env_int(
                "SIMULATOR_SEED",
                42,
            ),
            timeout_seconds=_env_float(
                "SIMULATOR_TIMEOUT_SECONDS",
                5.0,
            ),
        )

    def validate(self) -> None:
        if self.duration_seconds <= 0:
            raise ValueError("duration_seconds must be > 0")

        if self.request_rate <= 0:
            raise ValueError("request_rate must be > 0")

        if self.users < 0:
            raise ValueError("users cannot be negative")

        if self.assets < 0:
            raise ValueError("assets cannot be negative")

        if self.timeout_seconds <= 0:
            raise ValueError("timeout_seconds must be > 0")