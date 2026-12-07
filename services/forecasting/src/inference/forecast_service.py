"""Python implementation placeholder: services/forecasting/src/inference/forecast_service.py."""
from src.config import settings
from src.models.demand_forecaster import (
    DemandForecaster,
)
from src.models.model_registry import (
    ModelRegistry,
)
from src.schemas.forecast import (
    ForecastRequest,
    ForecastResponse,
)


class ForecastService:

    def __init__(self) -> None:

        self.forecaster = DemandForecaster(
            window=settings.default_window
        )

        self.registry = ModelRegistry()

        self.registry.register(
            settings.model_name,
            settings.model_version,
            stage="production",
        )

    def forecast(
        self,
        request: ForecastRequest,
    ) -> ForecastResponse:

        result = self.forecaster.predict(
            request.history,
            request.horizon,
        )

        return ForecastResponse(
            asset_id=request.asset_id,
            horizon=request.horizon,
            predictions=result.predictions,
            model_name=settings.model_name,
            model_version=settings.model_version,
            method=result.method,
        )