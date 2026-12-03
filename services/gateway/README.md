# Readme

# Asset Exchange Gateway

The Gateway Service is the external entry point for the Asset Exchange
platform.

It provides:

- Request authentication
- Correlation ID propagation
- Rate limiting
- Service routing
- Centralized gateway configuration
- Security headers
- Health endpoints

## Request flow

```text
                    ┌──────────────────────┐
                    │       Client         │
                    └──────────┬───────────┘
                               │
                               ▼
                    ┌──────────────────────┐
                    │       Gateway        │
                    │                      │
                    │ Authentication       │
                    │ Correlation ID       │
                    │ Rate Limiting        │
                    │ Routing              │
                    └──────────┬───────────┘
                               │
              ┌────────────────┼─────────────────┐
              │                │                 │
              ▼                ▼                 ▼
       Asset Service     Request Service    Event Service