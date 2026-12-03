
---

# `docs/03-architecture/service-catalog.md`

```markdown
# Service Catalog

| Service | Primary Responsibility | Port | Primary Data |
|---|---|---:|---|
| Gateway | API routing/security | 8080 | None |
| Identity | Authentication/users | 8081 | Users |
| Asset | Assets/capacity/availability | 8082 | Assets |
| Marketplace | Search/discovery | 8083 | Search projection |
| Reservation | Reservations | 8084 | Reservations |
| Allocation | Resource assignment | 8085 | Allocations |
| Pricing | Price calculation | 8086 | Pricing rules |
| Notification | Notifications | 8087 | Notification state |
| Forecasting | Forecasting/AI | 8088 | Forecast/model data |

## Gateway

### Owns

- API routing
- edge authentication
- rate limiting
- correlation IDs

### Does Not Own

- business transactions
- reservations
- pricing

---

## Identity

### Owns

- users
- roles
- authentication

### Does Not Own

- business reservations

---

## Asset

### Owns

- asset metadata
- asset status
- capacity
- availability

### Does Not Own

- customer reservations

---

## Marketplace

### Owns

- search projection
- discovery experience

### Does Not Own

- authoritative capacity reservations

---

## Reservation

### Owns

- reservation state
- capacity reservation transaction
- reservation idempotency

### Does Not Own

- provider-specific resource selection

---

## Pricing

### Owns

- pricing rules
- quotes
- quote expiration

### Does Not Own

- reservation capacity

---

## Allocation

### Owns

- resource matching
- provider allocation state
- reconciliation

### Does Not Own

- customer-facing search

---

## Notification

### Owns

- notification processing
- notification delivery abstraction

### Does Not Own

- reservation business state

---

## Forecasting

### Owns

- feature processing
- forecasts
- anomaly detection

### Does Not Own

- transactional reservation decisions