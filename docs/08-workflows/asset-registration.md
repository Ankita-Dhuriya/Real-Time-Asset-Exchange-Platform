# Asset Registration


---

# `docs/08-workflows/asset-registration.md`

```markdown
# Asset Registration Workflow

## Purpose

This workflow registers an asset into the platform and makes it eligible for availability and marketplace operations.

---

## Actors

- Provider
- Gateway
- Asset Service
- PostgreSQL
- Kafka
- Marketplace

---

## Flow

```text
Provider
   |
   | POST /api/v1/assets
   v
Gateway
   |
   v
Asset Service
   |
   +--> Authenticate
   +--> Authorize provider
   +--> Validate request
   |
   v
PostgreSQL
   |
   +--> Create asset
   +--> Create outbox event
   |
   v
COMMIT
   |
   v
Response
