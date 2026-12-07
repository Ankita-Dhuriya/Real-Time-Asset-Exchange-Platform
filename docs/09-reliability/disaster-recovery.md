# PLACEHOLDER
# Intentionally left unimplemented by design.
# Target: docs/09-reliability/disaster-recovery.md



---

# `docs/09-reliability/disaster-recovery.md`

```markdown
# Disaster Recovery

## Recovery Objectives

Production deployment should define:

- RPO
- RTO
- backup retention
- restore procedures
- failover strategy

Exact production values must be established from business requirements.

---

## PostgreSQL

PostgreSQL is the primary transactional authority.

Protection should include:

- automated backups
- point-in-time recovery
- WAL retention
- replica strategy
- restore testing

---

## Kafka

Kafka recovery should preserve required event history according to retention requirements.

Critical event streams should be recoverable or reconstructable.

---

## OpenSearch

OpenSearch is treated as a rebuildable projection.

Recovery strategy:

```text
PostgreSQL / Events
        |
        v
Rebuild indexing pipeline
        |
        v
OpenSearch