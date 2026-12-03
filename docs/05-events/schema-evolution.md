# Schema Evolution


---

# `docs/05-events/schema-evolution.md`

```markdown
# Event Schema Evolution

## Goal

Event schemas must evolve without unnecessarily breaking existing consumers.

---

## Compatibility

Prefer additive changes.

Example:

Version 1:

```json
{
  "assetId": "asset-1",
  "name": "Drone"
}