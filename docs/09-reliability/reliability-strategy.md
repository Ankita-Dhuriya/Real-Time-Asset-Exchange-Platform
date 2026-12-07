# Reliability Strategy


---

# `docs/09-reliability/reliability-principles.md`

```markdown
# Reliability Principles

## REL-001 — Protect Business Invariants

The following must never be violated:

```text
available_capacity >= 0
reserved_capacity >= 0
available_capacity + reserved_capacity <= total_capacity
