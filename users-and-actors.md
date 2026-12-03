# Users and Actors

## 1. Customer

The customer searches for assets and creates reservations.

### Responsibilities

- authenticate
- search assets
- review availability
- request pricing
- create reservations
- cancel reservations
- monitor reservation status

## 2. Provider

The provider owns or manages assets.

### Responsibilities

- register assets
- manage capacity
- define availability
- respond to allocation requests
- maintain provider resource status

## 3. Platform Operator

The operator monitors the platform.

### Responsibilities

- monitor health
- investigate incidents
- inspect system metrics
- manage operational configuration
- review anomalies
- respond to dependency failures

## 4. Administrator

The administrator manages platform-level configuration and access.

### Responsibilities

- manage users and roles
- configure platform settings
- inspect system state
- manage operational controls

## 5. External Provider System

An external provider system receives allocation requests.

It may expose:

- allocation APIs
- resource status
- completion status
- failure information

## 6. Event Consumers

Internal services consume domain events.

Examples:

- Marketplace
- Notification
- Allocation
- Forecasting
- Analytics

## 7. AI/Forecasting System

The forecasting service consumes operational data and generates:

- demand forecasts
- anomaly signals
- utilization insights

It is an analytical actor rather than the transactional system of record.

## Actor Interaction

```text
Customer ───────────► Gateway
                         │
Provider ───────────► Asset Service
                         │
Operator ──────────► Admin APIs
                         │
                         ▼
                    Domain Services
                         │
             ┌───────────┴───────────┐
             ▼                       ▼
        Provider Systems          AI/Forecasting