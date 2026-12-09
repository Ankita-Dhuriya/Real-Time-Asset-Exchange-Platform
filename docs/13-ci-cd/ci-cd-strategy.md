# Ci Cd Strategy


---

# `docs/13-ci-cd/ci-cd-overview.md`

```markdown
# CI/CD Overview

## Continuous Integration

CI validates every change before it becomes a release candidate.

Core CI responsibilities:

- compile
- unit test
- integration test
- contract test
- security test
- build containers
- validate infrastructure
- publish artifacts

---

## Continuous Delivery

CD promotes a validated release through environments.

```text
Development
     |
     v
Staging
     |
     v
Production