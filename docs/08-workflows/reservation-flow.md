# Reservation Flow


---

# `docs/08-workflows/reservation-flow.md`

```markdown
# Reservation Workflow

## Purpose

This is the most consistency-sensitive customer workflow.

It converts a customer's request into a transactional reservation.

---

## Flow

```text
Customer
   |
   v
Gateway
   |
   +--> Authentication
   |
   v
Reservation Service
   |
   +--> Idempotency
   |
   +--> Validate request
   |
   +--> Begin transaction
   |
   +--> Lock capacity
   |
   +--> Validate availability
   |
   +--> Validate capacity
   |
   +--> Create reservation
   |
   +--> Update capacity
   |
   +--> Create outbox event
   |
   +--> Commit
   |
   v
HTTP Response
