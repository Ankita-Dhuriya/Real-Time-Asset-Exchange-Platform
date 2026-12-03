# Consumer Groups
# Producer and Consumer Map

| Event | Producer | Primary Consumers |
|---|---|---|
| asset.created | Asset | Marketplace, Analytics |
| asset.updated | Asset | Marketplace, Analytics |
| capacity.updated | Asset | Marketplace, Reservation-related projections, Analytics |
| reservation.created | Reservation | Allocation, Notification, Forecasting, Analytics |
| reservation.confirmed | Reservation | Notification, Analytics |
| reservation.cancelled | Reservation | Allocation, Notification, Forecasting, Analytics |
| reservation.expired | Reservation | Notification, Analytics |
| allocation.created | Allocation | Notification, Analytics |
| allocation.completed | Allocation | Notification, Analytics |
| payment.status.changed | Payment boundary | Reservation, Notification, Analytics |
| demand.forecast.generated | Forecasting | Pricing, Analytics |
| anomaly.detected | Forecasting | Operations, Analytics |

---

## Ownership Rule

A consumer may maintain its own projection.

It should not directly modify another service's authoritative tables.

---

## Example

```text
Asset Service
     |
     | asset.created
     v
Kafka
     |
     v
Marketplace Consumer
     |
     v
OpenSearch projection