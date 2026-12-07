# Data Architecture


---

## `docs/06-data/data-architecture.md`

```markdown
# Data Architecture

## Overview

The platform uses PostgreSQL as the primary transactional database.

Supporting data systems include:

- Redis
- OpenSearch
- Kafka
- Observability storage

---

## Data Flow

```text
Client
  |
  v
Service
  |
  +--> PostgreSQL
  |
  +--> Redis
  |
  +--> Kafka
  |
  +--> OpenSearch