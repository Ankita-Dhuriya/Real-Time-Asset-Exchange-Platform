# Deployment Strategy


---

# `docs/13-ci-cd/deployment-workflow.md`

```markdown
# Deployment Workflow

## Deployment Flow

```text
Validated Commit
       |
       v
Build Artifact
       |
       v
Container Image
       |
       v
Registry
       |
       v
Kubernetes
       |
       v
Readiness
       |
       v
Smoke Tests
       |
       v
E2E