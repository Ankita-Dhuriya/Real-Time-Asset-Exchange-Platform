
---

# `docs/04-api/rate-limiting.md`

```markdown
# API Rate Limiting

## Purpose

Rate limiting protects the platform from:

- accidental overload
- abusive clients
- runaway retries
- denial-of-service patterns
- noisy tenants

---

## Gateway Enforcement

Rate limiting should primarily occur at the Gateway.

```text
Client
  |
  v
Gateway
  |
  +--> Rate Limit
  |
  v
Services