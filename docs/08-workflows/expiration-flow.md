# Expiration Flow


---

# `docs/08-workflows/expiration-flow.md`

```markdown
# Expiration Workflow

## Purpose

Expiration handles reservations that remain pending beyond their allowed lifetime.

---

## Trigger

The Reservation expiration job periodically identifies eligible reservations.

```text
Scheduler
    |
    v
ReservationExpirationJob
    |
    v
ReservationExpirationService
