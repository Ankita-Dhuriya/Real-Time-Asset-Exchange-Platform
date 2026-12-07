# Circuit Breaker


---

# `docs/09-reliability/circuit-breakers.md`

```markdown
# Circuit Breakers

## Purpose

Circuit breakers prevent repeated calls to an unhealthy dependency from consuming application resources and amplifying an outage.

---

## Current Implementation Status

The generated implementation contains:

```text
RetryPolicy
ProviderAdapter
AllocationReconciliationService
