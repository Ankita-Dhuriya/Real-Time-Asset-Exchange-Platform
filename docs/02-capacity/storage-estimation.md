
---

# `docs/02-capacity/storage-estimation.md`

```markdown
# Storage Estimation

## 1. Purpose

This document estimates persistent and temporary storage requirements.

The primary persistent datastore is PostgreSQL.

Additional storage is required for:

- Kafka
- OpenSearch
- Redis
- logs
- metrics
- traces
- model artifacts

---

## 2. Core Database Entities

| Entity | Estimated Records |
|---|---:|
| Users | 1,000,000 |
| Providers | 10,000 |
| Assets | 500,000 |
| Capacity records | 500,000 |
| Availability windows | 20,000,000 |
| Reservations/year | 365,000,000 |
| Allocations/year | 365,000,000 |
| Payments/year | 365,000,000 |
| Idempotency records | High churn |
| Audit events/year | 1B+ |

---

## 3. Reservation Storage

Assume average logical reservation record:

```text
~1 KB