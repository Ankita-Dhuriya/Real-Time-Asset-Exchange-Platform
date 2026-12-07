"""Python implementation placeholder: apps/simulator/src/reports/result_exporter.py."""
from __future__ import annotations

import json
from dataclasses import asdict
from pathlib import Path

from client import RequestResult
from reports.metrics_report import MetricsReport


class ResultExporter:
    def export_json(
        self,
        path: str | Path,
        report: MetricsReport,
        results: list[RequestResult],
    ) -> Path:
        output_path = Path(path)

        output_path.parent.mkdir(
            parents=True,
            exist_ok=True,
        )

        payload = {
            "metrics": asdict(report),
            "results": [
                asdict(result)
                for result in results
            ],
        }

        output_path.write_text(
            json.dumps(
                payload,
                indent=2,
            ),
            encoding="utf-8",
        )

        return output_path