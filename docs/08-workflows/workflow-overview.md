# Workflow Overview

# Workflow Overview

## Purpose

This directory documents the major business workflows of the Real-Time Asset Exchange platform.

The workflows connect:

- API contracts
- domain services
- database transactions
- domain events
- Kafka
- external providers
- notification
- forecasting
- failure recovery

---

## Core Business Journey

The primary customer journey is:

```text
Asset Registration
       |
       v
Availability Published
       |
       v
Marketplace Search
       |
       v
Price Quote
       |
       v
Reservation
       |
       v
Reservation Confirmation
       |
       v
Allocation
       |
       v
Provider Resource
