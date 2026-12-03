# System Context

## 1. Context

The Real-Time Asset Exchange sits between customers, asset providers,
external infrastructure, and operational systems.

```text
                    ┌─────────────────┐
                    │    Customers    │
                    └────────┬────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │ Asset Exchange  │
                    │    Platform     │
                    └───────┬─────────┘
                            │
             ┌──────────────┼──────────────┐
             │              │              │
             ▼              ▼              ▼
        Providers       Messaging      Observability
             │              │              │
             ▼              ▼              ▼
      External APIs       Kafka      Prometheus/OTEL