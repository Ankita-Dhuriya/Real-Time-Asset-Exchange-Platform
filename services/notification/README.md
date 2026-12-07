# Readme

# Notification Service

The Notification Service consumes reservation and allocation lifecycle events and
turns them into user-facing notifications.

## Responsibilities

- Reservation confirmation, cancellation, and expiration notifications
- Allocation success/failure notifications
- Email delivery through a simulated sender
- Push notification through a simulated sender
- Idempotent event handling
- Notification delivery audit trail
- Configurable channel enablement

## Architecture

```text
Reservation Service ──┐
                      ├──► Notification Service ──► Email / Push
Allocation Service ───┘