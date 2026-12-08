# Readme


---

# `docs/12-infrastructure/README.md`

```markdown
# Infrastructure Documentation

## Purpose

This directory documents the infrastructure architecture supporting the Real-Time Asset Exchange.

Infrastructure is defined using:

- Kubernetes
- Terraform
- Docker
- PostgreSQL
- Kafka
- Redis
- OpenSearch
- Prometheus
- OpenTelemetry
- Grafana

---

## Infrastructure Layers

```text
Cloud / Network
       |
       v
Kubernetes
       |
       +--> Application Services
       |
       +--> Monitoring
       |
       v
Stateful Infrastructure
       |
       +--> PostgreSQL
       +--> Kafka
       +--> Redis
       +--> OpenSearch
