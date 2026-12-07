# Data Retention


---

## `docs/06-data/data-retention.md`

```markdown
# Data Retention

## Initial Guidance

| Data | Suggested Retention |
|---|---|
| Active reservations | Business-defined |
| Historical reservations | Long-term |
| Audit events | 1+ years depending on requirements |
| Idempotency keys | TTL-based |
| Redis cache | TTL-based |
| Kafka events | 7–14 days initially |
| Logs | 7–30 days |
| Metrics | 30–90 days |
| Traces | 3–14 days |

These are initial planning values rather than regulatory requirements.

---

## Retention Principles

Retention should consider:

- business needs
- legal requirements
- privacy requirements
- operational debugging
- storage cost
- recovery requirements

---

## Deletion

Deletion of user or business data must respect applicable retention and compliance requirements.

Do not delete authoritative records solely because a derived cache has expired.