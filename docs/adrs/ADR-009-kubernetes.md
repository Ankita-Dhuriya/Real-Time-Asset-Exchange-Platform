# Adr 009 Kubernetes


---

# 10. `docs/adrs/ADR-009-kubernetes.md`

```markdown
# ADR-009: Kubernetes as Deployment Platform

## Status

Accepted

## Date

2026-09-28

## Context

The platform contains multiple independently deployable services with different scaling requirements.

Examples:

- Marketplace requires high read scaling.
- Reservation requires strong availability and controlled concurrency.
- Forecasting may have different CPU/memory requirements.
- Notification workloads may be bursty.
- Gateway requires horizontal scaling.

A container orchestration platform is therefore appropriate.

## Decision

Use Kubernetes as the target production deployment platform.

Each service can be deployed independently with:

- Deployment
- Service
- Horizontal Pod Autoscaler where appropriate
- ConfigMap
- Secret references
- NetworkPolicy

## Infrastructure

Infrastructure provisioning is represented using Terraform.

The architecture includes:

```text
Terraform
    |
    v
Cloud Infrastructure
    |
    v
Kubernetes
    |
    +--> Application Services
    +--> Supporting Infrastructure
    +--> Monitoring