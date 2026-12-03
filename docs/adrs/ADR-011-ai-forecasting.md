# Adr 011 Ai Forecasting


---

# 12. `docs/adrs/ADR-011-ai-forecasting.md`

```markdown
# ADR-011: AI-Based Demand Forecasting

## Status

Accepted

## Date

2026-09-28

## Context

The marketplace produces large volumes of operational data:

- Search activity
- Reservation activity
- Capacity utilization
- Asset usage
- Provider activity
- Time-based demand patterns
- Anomalies

Historical and real-time signals can be used to estimate future demand.

Potential applications include:

- Capacity planning
- Demand forecasting
- Pricing signals
- Operational alerts
- Provider planning
- Anomaly detection

However, AI predictions must not compromise transactional correctness.

## Decision

Introduce a dedicated Forecasting / AI service.

The service is implemented in Python and is separated from the transactional Kotlin services.

## AI Responsibilities

The forecasting service may:

- Build demand features
- Build utilization features
- Generate demand forecasts
- Detect anomalies
- Publish forecast events
- Provide advisory signals to pricing and operations

## AI Boundary

AI is explicitly **not authoritative**.

The following decisions remain deterministic:

- Reservation validity
- Capacity updates
- Reservation state transitions
- Allocation state transitions
- Financial transaction correctness
- Authorization

Conceptually:

```text
                    AI
                     |
              Demand Forecast
                     |
                     v
              Pricing / Planning
                     |
                     v
              Human / Rule Review