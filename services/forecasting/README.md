# Readme

# Forecasting / AI Service

The Forecasting Service provides demand forecasting, utilization features,
and anomaly detection for the Asset Exchange platform.

## Responsibilities

- Consume marketplace/reservation telemetry
- Build time-windowed demand and utilization features
- Forecast future demand
- Detect unusual utilization/demand observations
- Maintain a simulated model registry
- Expose deterministic inference APIs suitable for local development

## Architecture

```text
Marketplace / Reservation Events
              │
              ▼
        Event Consumer
              │
              ▼
       Feature Pipeline
         │          │
         ▼          ▼
 Demand Forecaster  Anomaly Detector
         │          │
         └──────┬───┘
                ▼
          Forecast API