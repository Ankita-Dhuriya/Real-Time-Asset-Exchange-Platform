# Idempotency Strategy


---

# `docs/09-reliability/idempotency.md`

```markdown
# Idempotency

## Purpose

Idempotency ensures that repeating the same logical request does not create duplicate business effects.

---

## Implementation

Shared components:

```text
shared/idempotency/IdempotencyKey.kt
shared/idempotency/IdempotencyService.kt
shared/idempotency/IdempotencyRepository.kt
