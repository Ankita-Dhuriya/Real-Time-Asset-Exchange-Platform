# Event Catalog


---

# `docs/05-events/event-catalog.md`

```markdown
# Event Catalog

## Asset Events

### asset.created

Produced when an asset is created.

Consumers may include:

- Marketplace
- Analytics
- Forecasting

---

### asset.updated

Produced when important asset metadata changes.

Consumers may include:

- Marketplace
- Analytics

---

### capacity.updated

Produced when asset capacity changes.

Consumers may include:

- Marketplace
- Reservation-related projections
- Analytics
- Forecasting

---

## Reservation Events

### reservation.created

Produced when a reservation is successfully created.

Consumers:

- Allocation
- Notification
- Forecasting
- Analytics

---

### reservation.confirmed

Produced when a reservation reaches confirmed state.

Consumers:

- Notification
- Analytics

---

### reservation.cancelled

Produced when a reservation is cancelled.

Consumers:

- Allocation
- Notification
- Forecasting
- Analytics

---

### reservation.expired

Produced when a reservation expires.

Consumers:

- Notification
- Analytics
- Capacity-related workflows

---

## Allocation Events

### allocation.created

Produced when allocation begins or is created.

Consumers:

- Notification
- Analytics

---

### allocation.completed

Produced when allocation completes.

Consumers:

- Notification
- Analytics

---

## Payment Event

### payment.status.changed

Represents a payment lifecycle status change.

The current payment schema is explicitly maintained as a contract placeholder until payment implementation is finalized.

---

## Forecasting Events

### demand.forecast.generated

Represents a generated demand forecast.

---

### anomaly.detected

Represents detection of an operational or demand anomaly.