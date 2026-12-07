# Failure Scenarios


---

# `docs/09-reliability/failure-model.md`

```markdown
# Failure Model

## Failure Classes

### Request Failures

Examples:

- malformed request
- authentication failure
- authorization failure
- validation failure

These should fail fast.

---

### Application Failures

Examples:

- process crash
- JVM restart
- container restart
- unhandled exception

Kubernetes restarts the affected workload.

Persistent business state remains in PostgreSQL.

---

### Database Failures

Potential effects:

- reservation creation unavailable
- capacity updates unavailable
- state transitions unavailable

Critical transactional operations should fail rather than operate against uncertain state.

---

### Kafka Failures

Potential effects:

- delayed asynchronous processing
- delayed notifications
- delayed search projections
- delayed forecasting
- delayed allocation processing

The outbox design allows business transactions to remain durable.

---

### Provider Failures

Examples:

- provider timeout
- provider rejection
- provider API unavailable
- provider returns inconsistent status

Allocation handles these through:

```text
timeout
retry
failure state
reconciliation