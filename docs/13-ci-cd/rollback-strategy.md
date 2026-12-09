# Rollback Strategy


---

# `docs/13-ci-cd/rollback-strategy.md`

```markdown
# Rollback Strategy

## Application Rollback

Kubernetes deployment history can be used to return to a previous application version.

Conceptually:

```text
Version N
   |
   v
Version N+1
   |
   X
failure
   |
   v
Version N