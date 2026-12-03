# Adr 003 Kafka


---

# 4. `docs/adrs/ADR-003-kafka.md`

```markdown
# ADR-003: Kafka as Event Backbone

## Status

Accepted

## Date

2026-09-28

## Context

The platform contains multiple workflows where asynchronous communication is preferable:

- Asset projection updates
- Reservation notifications
- Allocation processing
- Forecasting
- Analytics
- Marketplace indexing
- Demand signals
- Failure recovery

Synchronous service-to-service calls for every workflow would increase coupling and make downstream failures propagate directly to upstream transactions.

## Decision

Use Apache Kafka as the event backbone.

Business events are published using a standardized event envelope containing fields such as:

- eventId
- eventType
- eventVersion
- occurredAt
- producer
- correlationId
- causationId where available
- payload

## Event Categories

Examples include:

- `asset.created`
- `asset.updated`
- `capacity.updated`
- `reservation.created`
- `reservation.confirmed`
- `reservation.cancelled`
- `reservation.expired`
- `allocation.created`
- `allocation.completed`
- `payment.status.changed`
- `forecasting.demand.forecast.generated`
- `forecasting.anomaly.detected`

## Transactional Boundary

The intended production pattern is:

```text
Business Transaction
       |
       v
PostgreSQL
       |
       +--> Outbox Event
                |
                v
              Kafka
                |
       +--------+--------+
       |        |        |
       v        v        v
   Search   Notification AI