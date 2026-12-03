# Project Overview


---

# `docs/00-overview/project-overview.md`

```markdown
# Project Overview

## 1. Introduction

The Real-Time Asset Exchange is a distributed marketplace platform that
allows customers to discover, evaluate, reserve, and consume resources
made available by independent providers.

An "asset" represents a reservable resource.

Examples include:

- vehicles
- drones
- compute resources
- equipment
- delivery capacity
- storage capacity
- infrastructure resources
- specialized machines
- provider-operated resources

The architecture is intentionally generic so that the platform can support
multiple asset categories without redesigning the core reservation model.

## 2. System Context

```text
                         ┌───────────────────┐
                         │     Customers     │
                         └─────────┬─────────┘
                                   │
                                   ▼
                         ┌───────────────────┐
                         │      Gateway      │
                         └─────────┬─────────┘
                                   │
              ┌────────────────────┼────────────────────┐
              │                    │                    │
              ▼                    ▼                    ▼
       ┌─────────────┐      ┌─────────────┐      ┌─────────────┐
       │ Marketplace │      │ Reservation │      │   Pricing   │
       └──────┬──────┘      └──────┬──────┘      └──────┬──────┘
              │                    │                    │
              └────────────────────┼────────────────────┘
                                   │
                                   ▼
                           ┌──────────────┐
                           │  Allocation  │
                           └──────┬───────┘
                                  │
                                  ▼
                           ┌──────────────┐
                           │   Provider   │
                           └──────────────┘

              ┌─────────────────────────────────────────┐
              │ Event Bus / Kafka                       │
              └─────────────────────────────────────────┘
                       │                  │
                       ▼                  ▼
                Notification        Forecasting/AI
