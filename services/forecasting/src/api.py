"""Python implementation placeholder: services/forecasting/src/api.py."""
from fastapi import APIRouter, HTTPException

from src.inference.anomaly_service import AnomalyService
from src.inference.forecast_service import ForecastService
from src.schemas.forecast import (
    ForecastRequest,
    ForecastResponse,
)
from src.schemas.prediction import (
    AnomalyRequest,
    AnomalyResponse,
)


router = APIRouter()

forecast_service = ForecastService()
anomaly_service = AnomalyService()


@router.post(
    "/forecast",
    response_model=ForecastResponse,
)
def forecast(
    request: ForecastRequest,
) -> ForecastResponse:

    try:
        return forecast_service.forecast(request)

    except ValueError as exc:
        raise HTTPException(
            status_code=400,
            detail=str(exc),
        ) from exc


@router.post(
    "/anomaly",
    response_model=AnomalyResponse,
)
def anomaly(
    request: AnomalyRequest,
) -> AnomalyResponse:

    try:
        return anomaly_service.detect(request)

    except ValueError as exc:
        raise HTTPException(
            status_code=400,
            detail=str(exc),
        ) from exc