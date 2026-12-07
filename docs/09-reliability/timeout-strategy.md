# Timeout Strategy


---

# `docs/09-reliability/timeout-strategy.md`

```markdown
# Timeout Strategy

## Purpose

Every synchronous remote operation must have a bounded timeout.

---

## Timeout Layers

```text
Client
  |
Gateway timeout
  |
Service timeout
  |
HTTP client timeout
  |
Provider timeout