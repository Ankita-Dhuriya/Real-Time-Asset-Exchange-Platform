# Architecture Overview


---

# `docs/03-architecture/architecture-overview.md`

```markdown
# Architecture Overview

## 1. Architectural Style

The Real-Time Asset Exchange uses a combination of:

- service-oriented architecture
- event-driven architecture
- API-first design
- transactional relational storage
- distributed caching
- search indexing
- asynchronous processing

---

## 2. High-Level Architecture

```text
                         ┌──────────────────────┐
                         │      Clients         │
                         │ Web / Mobile / API   │
                         └──────────┬───────────┘
                                    │
                                    ▼
                         ┌──────────────────────┐
                         │       Gateway        │
                         └──────────┬───────────┘
                                    │
          ┌─────────────────────────┼─────────────────────────┐
          │                         │                         │
          ▼                         ▼                         ▼
   ┌────────────┐          ┌──────────────┐          ┌────────────┐
   │   Identity │          │ Marketplace  │          │  Pricing   │
   └────────────┘          └──────┬───────┘          └─────┬──────┘
                                  │                         │
                                  ▼                         │
                            ┌───────────┐                   │
                            │ OpenSearch│                   │
                            └───────────┘                   │
                                                           │
          ┌────────────────────────────────────────────────┘
          │
          ▼
   ┌──────────────┐
   │ Reservation  │
   └───────┬──────┘
           │
           ▼
   ┌──────────────┐
   │  Allocation  │
   └───────┬──────┘
           │
           ▼
   ┌──────────────┐
   │   Providers  │
   └──────────────┘

              ┌─────────────────────┐
              │        Kafka        │
              └──────────┬──────────┘
                         │
              ┌──────────┼──────────┐
              ▼          ▼          ▼
        Notification  Forecasting  Analytics

              ┌─────────────────────┐
              │    PostgreSQL       │
              └─────────────────────┘

              ┌─────────────────────┐
              │       Redis         │
              └─────────────────────┘