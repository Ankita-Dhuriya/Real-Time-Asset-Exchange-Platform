# SIMULATED
# Local/mock implementation boundary; replace with an external integration when required.
# Target: services/forecasting/src/models/model_registry.py
from dataclasses import dataclass
from datetime import datetime, timezone


@dataclass(frozen=True)
class ModelVersion:
    model_name: str
    version: str
    stage: str
    registered_at: datetime


class ModelRegistry:
    """
    SIMULATED in-memory model registry.

    Production alternatives:
    - MLflow
    - SageMaker Model Registry
    - Vertex AI
    - internal ML platform
    """

    def __init__(self) -> None:
        self._models: dict[
            str,
            ModelVersion,
        ] = {}

    def register(
        self,
        model_name: str,
        version: str,
        stage: str = "candidate",
    ) -> ModelVersion:

        model = ModelVersion(
            model_name=model_name,
            version=version,
            stage=stage,
            registered_at=datetime.now(
                timezone.utc
            ),
        )

        self._models[
            f"{model_name}:{version}"
        ] = model

        return model

    def promote(
        self,
        model_name: str,
        version: str,
        stage: str,
    ) -> ModelVersion:

        key = f"{model_name}:{version}"

        if key not in self._models:
            raise KeyError(
                f"Model not registered: {key}"
            )

        current = self._models[key]

        promoted = ModelVersion(
            model_name=current.model_name,
            version=current.version,
            stage=stage,
            registered_at=current.registered_at,
        )

        self._models[key] = promoted

        return promoted

    def get(
        self,
        model_name: str,
        version: str,
    ) -> ModelVersion | None:

        return self._models.get(
            f"{model_name}:{version}"
        )