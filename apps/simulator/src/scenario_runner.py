"""Python implementation placeholder: apps/simulator/src/scenario_runner.py."""
from __future__ import annotations

import time
from dataclasses import dataclass

from client import RequestResult, SimulatorClient
from config import SimulatorConfig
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
    ) -> None:
        config.validate()

        self.config = config
        self.client = client

        self.users = UserGenerator(
            seed=config.seed
        ).generate(config.users)

        self.assets = AssetGenerator(
            seed=config.seed
        ).generate(config.assets)

        self.request_generator = RequestGenerator(
            seed=config.seed
        )

        self.traffic = NormalTraffic(
            rate=config.request_rate,
            seed=config.seed,
        )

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

                result = self.client.send(request)
                results.append(result)

            time.sleep(1)

        return ScenarioResult(
            report=build_report(results),
            results=results,
        )