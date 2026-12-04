# Readme

# Reservation Service

The Reservation Service manages the transactional lifecycle of asset reservations.

It is responsible for:

- Creating reservations
- Confirming reservations
- Cancelling reservations
- Expiring reservations
- Preventing double booking
- Capacity locking
- Idempotent reservation creation
- Reservation state transitions
- Publishing reservation domain events
- Handling concurrent reservation attempts

## Core principle

Marketplace search answers:

> "Which assets appear to be available?"

Reservation answers:

> "Can this specific reservation be committed safely?"

The Marketplace Service is eventually consistent.

The Reservation Service is the transactional boundary for committing capacity.

## Reservation lifecycle

```text
                 ┌──────────────┐
                 │   PENDING    │
                 └──────┬───────┘
                        │
             ┌──────────┴──────────┐
             │                     │
             ▼                     ▼
        ┌───────────┐         ┌───────────┐
        │ CONFIRMED │         │ CANCELLED │
        └───────────┘         └───────────┘
             ▲
             │
             │
        ┌────┴─────┐
        │ EXPIRED  │
        └──────────┘