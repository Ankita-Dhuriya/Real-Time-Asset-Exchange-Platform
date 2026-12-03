# Reservation


---

## `docs/07-domain/reservation-domain.md`

```markdown
# Reservation Domain

## Responsibility

Reservation owns the customer's booking commitment.

---

## Components

```text
ReservationService
CancellationService
ReservationStateMachine
ReservationExpirationService
ReservationRepository
CapacityLockRepository
IdempotencyRepository
ReservationExpirationJob