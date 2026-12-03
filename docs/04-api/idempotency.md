
---

# `docs/04-api/idempotency.md`

```markdown
# API Idempotency

## Purpose

Idempotency prevents retrying the same logical operation from creating duplicate business state.

This is particularly important for:

```text
POST /reservations
POST /allocations