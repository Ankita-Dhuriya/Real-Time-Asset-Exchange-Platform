# Terraform


---

# `docs/12-infrastructure/terraform.md`

```markdown
# Terraform

## Purpose

Terraform provisions infrastructure declaratively.

---

## Existing Structure

```text
infra/terraform/
├── main.tf
├── variables.tf
├── outputs.tf
├── providers.tf
├── modules/
│   ├── network
│   ├── database
│   ├── redis
│   ├── kafka
│   ├── opensearch
│   └── kubernetes
└── environments/
    ├── dev
    ├── staging
    └── production