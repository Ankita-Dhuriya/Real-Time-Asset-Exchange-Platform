# Capacity Estimation

## 1. Purpose

This document defines the initial capacity model for the Real-Time Asset
Exchange.

The estimates are intended for:

- architecture sizing
- infrastructure planning
- load-test design
- Kubernetes scaling
- database sizing
- Kafka partition planning
- Redis sizing
- future production planning

These are engineering planning assumptions rather than measured production
capacity.

---

## 2. Baseline Assumptions

The baseline workload assumes:

| Parameter | Baseline |
|---|---:|
| Registered users | 1,000,000 |
| Active assets | 500,000 |
| Providers | 10,000 |
| Daily active users | 100,000 |
| Daily searches | 10,000,000 |
| Daily availability checks | 5,000,000 |
| Daily reservations | 1,000,000 |
| Daily cancellations | 100,000 |
| Daily domain events | 10,000,000 |

---

## 3. Average Request Rate

For a 24-hour day:

```text
Average RPS = Daily Requests / 86,400