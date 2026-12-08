# Deployment Architecture


---

# `docs/12-infrastructure/deployment-strategy.md`

```markdown
# Deployment Strategy

## Deployment Flow

```text
Code
 |
 v
Build
 |
 v
Test
 |
 v
Container Image
 |
 v
Registry
 |
 v
Terraform / Infrastructure
 |
 v
Kubernetes
 |
 v
Deployment
 |
 v
Health Validation
