"""Python implementation placeholder: services/forecasting/src/config.py."""
from dataclasses import dataclass
import os


@dataclass(frozen=True)
class Settings:
    service_name: str = os.getenv(
        "SERVICE_NAME",
        "forecasting-service",
    )

    model_name: str = os.getenv(
        "FORECAST_MODEL",
        "baseline-moving-average",
    )

    model_version: str = os.getenv(
        "FORECAST_MODEL_VERSION",
        "1.0.0",
    )

    anomaly_z_threshold: float = float(
        os.getenv(
            "ANOMALY_Z_THRESHOLD",
            "3.0",
        )
    )

    default_window: int = int(
        os.getenv(
            "FEATURE_WINDOW",
            "7",
        )
    )


settings = Settings()