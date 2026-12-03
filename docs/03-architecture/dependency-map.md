# Dependency Map

## 1. Dependency Rules

- **Synchronous calls (`-->`)**: Permitted from the **API Gateway** to core
  domain services, and from **Allocation Service** to **External Provider APIs**
  during fulfillment/reconciliation. Services should avoid deep synchronous
  chains across domain boundaries.
- **Asynchronous events (`Kafka`)**: Used to decouple state changes across bounded
  contexts (such as **Marketplace**, **Notification**, and **Forecasting**).
- **Authoritative storage (`PostgreSQL`)**: Accessed only by services that own
  transactional domain state (**Identity**, **Asset**, **Marketplace** projection
  store if applicable, **Reservation**, **Allocation**, **Pricing**). **Forecasting**
  relies on **Kafka** rather than direct `PostgreSQL` access.

---

## 2. Logical Dependency Graph

```text
                         ┌──────────────┐
                         │   Gateway    │
                         └──────┬───────┘
                                │
        ┌──────────┬────────────┼────────────┬────────────┬────────────┐
        ▼          ▼            ▼            ▼            ▼            ▼
   Identity     Asset      Marketplace  Reservation  Allocation    Pricing
        │          │            │            │            │            │
        │          │      ┌─────┴─────┐      │            │            │
        │          │      ▼           ▼      │            │            │
        │          │  OpenSearch   Redis     │            │            │
        │          │                         │            │            │
        ▼          ▼                         ▼            ▼            ▼
   ┌──────────────────────────────────────────────────────────────────────┐
   │                        PostgreSQL (Authoritative)                    │
   └──────────────────────────────────────────────────────────────────────┘
                   │                         │
                   ▼                         ▼
             ┌───────────┐             ┌───────────┐
             │   Kafka   │             │  External │
             └─────┬─────┘             │ Providers │
                   │                   └───────────┘
         ┌─────────┼─────────┐
         ▼         ▼         ▼
   Marketplace Notification Forecasting