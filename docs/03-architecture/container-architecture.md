
---

# `docs/03-architecture/container-architecture.md`

```markdown
# Container Architecture

## 1. Containers

The logical containers are:

| Container | Responsibility |
|---|---|
| Gateway | API gateway and edge controls |
| Identity | Authentication and users |
| Asset | Asset/capacity/availability |
| Marketplace | Search and discovery |
| Reservation | Reservation lifecycle |
| Pricing | Price calculation |
| Allocation | Provider resource allocation |
| Notification | Customer notifications |
| Forecasting | AI forecasting and anomaly detection |
| PostgreSQL | Transactional persistence |
| Redis | Cache and coordination |
| Kafka | Event streaming |
| OpenSearch | Search indexing |
| Prometheus | Metrics |
| Grafana | Dashboards |
| OpenTelemetry Collector | Trace/telemetry collection |

## 2. Container Relationships

```text
Gateway
 ├── Identity
 ├── Marketplace
 ├── Asset
 ├── Reservation
 ├── Pricing
 └── Allocation

Reservation
 ├── PostgreSQL
 └── Kafka

Asset
 ├── PostgreSQL
 └── Kafka

Marketplace
 ├── OpenSearch
 ├── Redis
 └── Kafka

Pricing
 └── Redis

Allocation
 ├── PostgreSQL
 └── Provider APIs

Notification
 └── Kafka

Forecasting
 ├── Kafka
 └── Model/Data Storage

All Services
 └── Observability