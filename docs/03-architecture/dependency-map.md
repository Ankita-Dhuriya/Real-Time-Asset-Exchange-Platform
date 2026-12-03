
---

# `docs/03-architecture/dependency-map.md`

```markdown
# Dependency Map

## 1. Logical Dependency Graph

```text
                         ┌──────────────┐
                         │   Gateway    │
                         └──────┬───────┘
                                │
             ┌──────────────────┼──────────────────┐
             │                  │                  │
             ▼                  ▼                  ▼
        Identity          Marketplace          Pricing
                                │
                                ▼
                            OpenSearch
                                │
                                ▼
                             Redis

             ┌──────────────────┐
             │   Reservation    │
             └────────┬─────────┘
                      │
             ┌────────┴─────────┐
             ▼                  ▼
         PostgreSQL            Kafka
             │                  │
             │        ┌─────────┼─────────┐
             │        ▼         ▼         ▼
             │  Allocation  Notification Forecasting
             │
             ▼
        Transactional
           State