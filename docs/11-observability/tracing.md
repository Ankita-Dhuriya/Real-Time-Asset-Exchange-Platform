# Tracing


---

# `docs/11-observability/distributed-tracing.md`

```markdown
# Distributed Tracing

## Purpose

Distributed tracing follows a request across multiple services.

---

## Example

```text
Customer
   |
   v
Gateway
   |
   v
Marketplace
   |
   v
Pricing
   |
   v
Reservation
   |
   v
PostgreSQL
   |
   v
Kafka
   |
   +--> Allocation
   |
   +--> Notification
   |
   +--> Forecasting
