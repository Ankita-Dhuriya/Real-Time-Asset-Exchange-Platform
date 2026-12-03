```markdown
# Consistency Rules

## 1. Purpose

The platform intentionally pairs **strong (transactional) consistency** where
business invariants must never be violated with **eventual consistency** where
low latency, high throughput, or cross-service decoupling is prioritized.

---

## 2. Consistency Classification

| Data / Boundary | Consistency Model | Enforcement Mechanism |
|---|---|---|
| **Reservation state & capacity lock** | Strong / transactional | Single `PostgreSQL` ACID transaction + row/capacity locking |
| **Transactional outbox events** | Strong (with authoritative write) | Written atomically in the same `PostgreSQL` transaction as the state change |
| **Asset & pricing definitions** | Strong / transactional | Single-service `PostgreSQL` ACID transactions |
| **Allocation fulfillment & reconciliation** | Transactional local state + eventual external sync | Local `PostgreSQL` state transitions + async retries/reconciliation with external providers |
| **Marketplace search index (`OpenSearch`)** | Eventually consistent | Asynchronous `Kafka` event consumers updating search projections |
| **Marketplace & idempotency cache (`Redis`)** | Eventually consistent (cache) / atomic key check | TTL expiration and event-driven invalidation/updates |
| **Notifications** | Eventually consistent | Asynchronous `Kafka` consumption with at-least-once delivery and idempotent retries |
| **Forecasts & analytics** | Eventually consistent | Asynchronous `Kafka` event stream ingestion |

---

## 3. Strong Consistency: Reservation & Outbox Transaction

Reservation creation and capacity locking execute atomically within a single
database transaction so state and outbox emission cannot diverge:

```text
BEGIN TRANSACTION
   │
   ├── Check idempotency key / lock target capacity
   ├── Validate available capacity invariant
   ├── Decrement available capacity / increment reserved capacity
   ├── Persist reservation record (authoritative state)
   ├── Append domain event to outbox table
   │
COMMIT
   │
   ▼ (Relay / CDC publishes outbox to Kafka)
Async consumers (Marketplace, Notification, Forecasting, Pricing)