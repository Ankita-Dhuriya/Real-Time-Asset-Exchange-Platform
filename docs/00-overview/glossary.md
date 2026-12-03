
---

# `docs/00-overview/glossary.md`

```markdown
# Glossary

| Term | Definition |
|---|---|
| Asset | A resource that can be discovered or reserved |
| Provider | Organization or system supplying assets |
| Capacity | Quantity of an asset available for reservation |
| Availability | Time period during which an asset can potentially be used |
| Reservation | Customer commitment to consume capacity |
| Allocation | Assignment of a specific provider resource to a reservation |
| Marketplace | Discovery layer for assets and availability |
| Price Quote | Calculated price offered for a proposed reservation |
| Pricing Rule | Rule contributing to a final price |
| Demand Level | Signal representing current or predicted demand |
| Event | Immutable message describing a business occurrence |
| Event Consumer | Service that processes an event |
| Idempotency | Property where repeating an operation does not create additional side effects |
| Correlation ID | Identifier used to trace a request across services |
| Capacity Lock | Concurrency mechanism protecting reservable capacity |
| Outbox | Persistent database record used to reliably publish events |
| DLQ | Dead Letter Queue containing messages that cannot currently be processed |
| Provider Adapter | Abstraction for integrating with an external provider |
| Forecast | Prediction of future demand or utilization |
| Anomaly | Significant deviation from expected behavior |
| SLO | Service Level Objective |
| SLA | Service Level Agreement |
| p95 | 95th percentile latency |
| p99 | 99th percentile latency |
| RTO | Recovery Time Objective |
| RPO | Recovery Point Objective |
| Gateway | External API entry point |
| RBAC | Role-Based Access Control |
| HPA | Horizontal Pod Autoscaler |
| OTEL | OpenTelemetry |
| Kafka | Distributed event streaming platform |
| Redis | In-memory data store used for caching and coordination |
| OpenSearch | Search and indexing platform |
| Reservation State Machine | Rules governing valid reservation transitions |
| Reconciliation | Process of aligning platform state with provider state |