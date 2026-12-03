# Readme

# Event Contracts

The Event Contracts module defines the asynchronous event schemas exchanged between services in the Real-Time Asset Exchange platform.

These contracts provide a stable integration boundary between:

- Asset Service
- Marketplace Service
- Reservation Service
- Allocation Service
- Pricing Service
- Payment Service
- Notification Service
- Forecasting / AI Service
- Analytics and downstream consumers

The contracts use JSON Schema Draft 2020-12.

---

## 1. Event Architecture

```text
                         ┌─────────────────────┐
                         │    Event Producer   │
                         └──────────┬──────────┘
                                    │
                                    ▼
                         ┌─────────────────────┐
                         │   Event Envelope    │
                         ├─────────────────────┤
                         │ eventId             │
                         │ eventType           │
                         │ eventVersion        │
                         │ occurredAt          │
                         │ producer             │
                         │ correlationId        │
                         │ payload              │
                         └──────────┬──────────┘
                                    │
                                    ▼
                         ┌─────────────────────┐
                         │ Event Broker / Bus   │
                         │ Kafka / Pulsar       │
                         └──────────┬──────────┘
                                    │
              ┌─────────────────────┼─────────────────────┐
              ▼                     ▼                     ▼
        Marketplace           Notification          Forecasting
        Reservation           Analytics             AI / ML
        Allocation            Audit                  Monitoring