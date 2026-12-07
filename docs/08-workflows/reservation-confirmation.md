# Reservation Confirmation


---

# `docs/08-workflows/reservation-confirmation.md`

```markdown
# Reservation Confirmation Workflow

## Purpose

Confirmation represents the transition of a reservation from a provisional/accepted state into its confirmed lifecycle state.

The exact transition rules are controlled by the Reservation state machine.

---

## Conceptual Flow

```text
Reservation
    |
    v
PENDING
    |
    | validation/business confirmation
    v
CONFIRMED
    |
    v
reservation.confirmed