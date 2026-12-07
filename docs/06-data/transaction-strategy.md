# Transaction Strategy


---

## `docs/06-data/transaction-strategy.md`

```markdown
# Transaction Strategy

## Transaction Boundary

A transaction should represent one coherent business operation.

---

## Reservation Example

```text
BEGIN
  |
  +--> lock capacity
  |
  +--> validate
  |
  +--> modify capacity
  |
  +--> create reservation
  |
  +--> create outbox event
  |
COMMIT