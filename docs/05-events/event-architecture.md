# Event Architecture


---

# `docs/05-events/event-architecture.md`

```markdown
# Event Architecture

## Event Flow

```text
                    PostgreSQL
                        |
                 Business Transaction
                        |
                        v
                  Outbox Record
                        |
                        v
                Outbox Publisher
                        |
                        v
                      Kafka
                        |
        +---------------+----------------+
        |               |                |
        v               v                v
   Allocation      Notification      Forecasting
        |
        v
 Provider Systems