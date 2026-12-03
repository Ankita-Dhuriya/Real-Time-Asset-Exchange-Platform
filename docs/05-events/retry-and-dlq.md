# Retry And Dlq


---

# `docs/05-events/retry-and-dead-letter.md`

```markdown
# Retry and Dead-Letter Strategy

## Retryable Failures

Examples:

- temporary database outage
- Kafka/network interruption
- provider timeout
- temporary dependency failure

---

## Non-Retryable Failures

Examples:

- invalid schema
- unsupported event version
- permanently invalid business data
- security violation

---

## Retry Strategy

Use bounded exponential backoff.

Example:

```text
Attempt 1 -> immediate
Attempt 2 -> short delay
Attempt 3 -> longer delay
Attempt 4 -> longer delay