
---

# `docs/01-requirements/requirements-traceability-matrix.md`

```markdown
# Requirements Traceability Matrix

This matrix connects requirements to major implementation areas and tests.

| Requirement | Area | Implementation | Validation |
|---|---|---|---|
| FR-001 | Authentication | Identity Service | Authentication Tests |
| FR-002 | Token Validation | Gateway / Identity | Security Tests |
| FR-003 | Authorization | Shared Auth | Authorization Tests |
| FR-010 | Asset Creation | Asset Service | Asset Service Tests |
| FR-011 | Asset Retrieval | Asset Service | Asset Service Tests |
| FR-020 | Availability | Asset Service | Availability Tests |
| FR-022 | Capacity | Asset Service / DB | Capacity Tests |
| FR-023 | Capacity Safety | Reservation / DB | Concurrency Tests |
| FR-030 | Search | Marketplace | Marketplace E2E |
| FR-032 | Availability Search | Marketplace | Availability Search Tests |
| FR-040 | Pricing | Pricing Service | Pricing Tests |
| FR-041 | Pricing Rules | Pricing Service | Dynamic Pricing Tests |
| FR-045 | Quote Expiration | Pricing Service | Pricing Tests |
| FR-050 | Reservation | Reservation Service | Reservation Tests |
| FR-051 | Idempotency | Shared Idempotency | Idempotency Tests |
| FR-052 | State Machine | Reservation Service | State Machine Tests |
| FR-053 | Cancellation | Reservation Service | Cancellation Tests |
| FR-055 | Concurrency | Reservation / DB | Double Reservation Tests |
| FR-060 | Allocation | Allocation Service | Allocation Tests |
| FR-061 | Resource Matching | Allocation Service | Matcher Tests |
| FR-062 | Provider Adapter | Allocation Service | Allocation Tests |
| FR-063 | Reconciliation | Allocation Service | Reconciliation Tests |
| FR-070 | Notifications | Notification Service | Notification Tests |
| FR-080 | Domain Events | Shared Events / Services | Event Contract Tests |
| FR-082 | Idempotent Consumers | Event Consumers | Duplicate Event Tests |
| FR-083 | Retry | Kafka Infrastructure | Kafka Integration Tests |
| FR-084 | DLQ | Kafka Infrastructure | Chaos Tests |
| FR-090 | Forecasting | Forecasting Service | Forecasting Tests |
| FR-092 | Anomaly Detection | Forecasting Service | Anomaly Tests |
| FR-100 | Health | Actuator | Integration Tests |
| NFR-001 | Availability | Kubernetes | Infrastructure Monitoring |
| NFR-002 | Correctness | DB / Reservation | Concurrency Tests |
| NFR-004 | Performance | All Services | Load Tests |
| NFR-005 | Scalability | Kubernetes HPA | Load / Stress Tests |
| NFR-006 | Fault Isolation | Service Resilience | Chaos Tests |
| NFR-007 | Event Reliability | Kafka / Outbox | Broker Failure Tests |
| NFR-008 | Observability | OTEL / Logging | Observability Checks |
| NFR-009 | Security | Gateway / Identity | Security Tests |
| NFR-010 | Data Protection | Logging | Security Review |
| NFR-013 | Testability | Test Suite | CI Test Execution |
| AI-001 | Demand Forecast | Forecasting Service | Forecast Tests |
| AI-002 | Anomaly Detection | Forecasting Service | Anomaly Tests |

## Coverage Principle

Every P0 requirement should have at least one automated validation path.

Critical requirements should ideally have multiple validation layers:

```text
Unit
  +
Integration
  +
Contract
  +
E2E
  +
Concurrency / Failure Testing