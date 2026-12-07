# Security Architecture


---

## D06 reliability/security relationship

The resulting architecture is:

```text
                         ┌─────────────────────┐
                         │       Gateway       │
                         │ Auth + Rate Limit   │
                         └──────────┬──────────┘
                                    │
                    ┌───────────────┼────────────────┐
                    │               │                │
                    v               v                v
              Authentication   Authorization    Idempotency
                    │               │                │
                    └───────────────┼────────────────┘
                                    │
                                    v
                           ┌─────────────────┐
                           │ Domain Services │
                           └────────┬────────┘
                                    │
                  ┌─────────────────┼─────────────────┐
                  │                 │                 │
                  v                 v                 v
             Concurrency        Timeouts          Retries
                  │                 │                 │
                  v                 v                 v
             PostgreSQL       Dependencies       Kafka/Providers
                  │                                   │
                  v                                   v
               Outbox                           Reconciliation
                  │
                  v
                Kafka
