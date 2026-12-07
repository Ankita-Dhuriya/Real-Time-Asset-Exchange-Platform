"""Deterministic scenario runner for reproducible simulation workloads."""
from __future__ import annotations

import time
from dataclasses import dataclass
from typing import Callable

from client import RequestResult, SimulatorClient
from config import SimulatorConfig
from failures.database_failure import DatabaseFailureInjector
from failures.dependency_failure import DependencyFailureInjector
from generators.asset_generator import AssetGenerator
from generators.request_generator import RequestGenerator
from generators.user_generator import UserGenerator
from reports.metrics_report import (
    MetricsReport,
    build_report,
)
from traffic.normal_traffic import NormalTraffic


@dataclass(frozen=True)
class ScenarioResult:
    report: MetricsReport
    results: list[RequestResult]


class ScenarioRunner:
    def __init__(
        self,
        config: SimulatorConfig,
        client: SimulatorClient,
        dependency_failure_probability: float = 0.0,
        database_failure_probability: float = 0.0,
        sleeper: Callable[[float], None] = time.sleep,
    ) -> None:
        config.validate()

        self.config = config
        self.client = client
        self._sleeper = sleeper

        self.users = UserGenerator(seed=config.seed).generate(config.users)
        self.assets = AssetGenerator(seed=config.seed).generate(config.assets)
        self.request_generator = RequestGenerator(seed=config.seed)
        self.traffic = NormalTraffic(
            rate=config.request_rate,
            seed=config.seed,
        )
        self.dependency_failure_injector = DependencyFailureInjector(
            failure_probability=dependency_failure_probability,
            seed=config.seed,
        )
        self.database_failure_injector = DatabaseFailureInjector(
            failure_probability=database_failure_probability,
            seed=config.seed,
        )

    def reset_deterministic_state(self) -> None:
        self.users = UserGenerator(seed=self.config.seed).generate(self.config.users)
        self.assets = AssetGenerator(seed=self.config.seed).generate(self.config.assets)
        self.request_generator = RequestGenerator(seed=self.config.seed)
        self.traffic = NormalTraffic(
            rate=self.config.request_rate,
            seed=self.config.seed,
        )
        self.dependency_failure_injector.reset(self.config.seed)
        self.database_failure_injector.reset(self.config.seed)

    def run(self) -> ScenarioResult:
        results: list[RequestResult] = []

        if not self.users or not self.assets:
            return ScenarioResult(
                report=build_report(results),
                results=results,
            )

        for _ in range(self.config.duration_seconds):
            requests = self.traffic.requests_for_second()

            for _ in range(requests):
                request = self.request_generator.generate(
                    users=self.users,
                    assets=self.assets,
                )

                result = self.dependency_failure_injector.execute(
                    lambda req=request: self.database_failure_injector.execute(
                        lambda r=req: self.client.send(r)
                    )
                )
                results.append(result)

            self._sleeper(1)

        return ScenarioResult(
            report=build_report(results),
            results=results,
        )