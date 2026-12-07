# Cancellation Flow


---

# `docs/08-workflows/cancellation-flow.md`

```markdown
# Cancellation Workflow

## Purpose

Cancellation releases or changes the business commitment represented by a reservation.

---

## Flow

```text
Customer
   |
   v
Gateway
   |
   v
Reservation Service
   |
   +--> Authenticate
   +--> Authorize
   +--> Load reservation
   +--> Validate state
   |
   v
Transaction
   |
   +--> Update reservation state
   +--> Restore capacity where applicable
   +--> Create outbox event
   |
   v
COMMIT