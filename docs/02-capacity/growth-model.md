
---

# `docs/02-capacity/growth-model.md`

```markdown
# Growth Model

## 1. Purpose

This document describes how infrastructure requirements are expected to
grow as platform adoption increases.

---

## 2. Growth Variables

The primary growth variables are:

- users
- providers
- assets
- reservations
- search traffic
- events
- availability windows
- audit records
- forecasting data

---

## 3. Three-Year Planning Model

| Metric | Year 1 | Year 2 | Year 3 |
|---|---:|---:|---:|
| Users | 1M | 3M | 10M |
| Providers | 10K | 30K | 100K |
| Assets | 500K | 1.5M | 5M |
| Daily searches | 10M | 40M | 150M |
| Daily reservations | 1M | 4M | 15M |
| Daily events | 10M | 50M | 200M |

These are planning scenarios rather than forecasts of actual adoption.

---

## 4. Growth Pattern

The system should not assume every component grows at the same rate.

```text
Users
  ↓
Search Traffic
  ↓
Marketplace Capacity

Reservations
  ↓
Transactional Database

Events
  ↓
Kafka Capacity

Assets
  ↓
OpenSearch Capacity