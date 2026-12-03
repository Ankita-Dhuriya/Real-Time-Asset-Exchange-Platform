
---

# `docs/03-architecture/consistency-rules.md`

```markdown
# Consistency Rules

## 1. Purpose

The platform intentionally uses different consistency models for different
types of data.

Not every component requires strong consistency.

---

## 2. Consistency Classification

| Data | Consistency |
|---|---|
| Reservation state | Strong / transactional |
| Capacity reservation | Strong / transactional |
| Allocation state | Transactional + reconciled |
| Asset metadata | Transactional |
| Search index | Eventually consistent |
| Redis cache | Eventually consistent |
| Notifications | Eventually consistent |
| Forecasts | Eventually consistent |
| Analytics | Eventually consistent |

---

## 3. Reservation Consistency

Reservation creation must be transactional.

Conceptually:

```text
BEGIN
   │
   ├── Lock capacity
   ├── Validate available capacity
   ├── Reduce available capacity
   ├── Increase reserved capacity
   ├── Create reservation
   ├── Create outbox event
   │
COMMIT