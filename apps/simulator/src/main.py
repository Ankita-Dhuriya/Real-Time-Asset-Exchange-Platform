"""Python implementation placeholder: apps/simulator/src/main.py."""
from __future__ import annotations

import argparse

from client import SimulatorClient
from config import SimulatorConfig
from reports.result_exporter import ResultExporter
from scenario_runner import ScenarioRunner


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Run simulator scenarios."
    )

    parser.add_argument(
        "--output",
        default="simulation-results.json",
        help="Output JSON file.",
    )

    return parser.parse_args()


def main() -> None:
    args = parse_args()

    config = SimulatorConfig.from_env()

    client = SimulatorClient(
        base_url=config.base_url,
        timeout_seconds=config.timeout_seconds,
    )

    runner = ScenarioRunner(
        config=config,
        client=client,
    )

    result = runner.run()

    exporter = ResultExporter()

    output_path = exporter.export_json(
        path=args.output,
        report=result.report,
        results=result.results,
    )

    print("Simulation completed")
    print(f"Requests: {result.report.total_requests}")
    print(
        f"Successful: "
        f"{result.report.successful_requests}"
    )
    print(
        f"Failed: "
        f"{result.report.failed_requests}"
    )
    print(
        f"Success rate: "
        f"{result.report.success_rate:.2%}"
    )
    print(
        f"Average latency: "
        f"{result.report.average_latency_ms:.2f} ms"
    )
    print(f"Results: {output_path}")


if __name__ == "__main__":
    main()