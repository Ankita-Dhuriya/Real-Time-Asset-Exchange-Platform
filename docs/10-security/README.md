# Readme


---

# `docs/10-security/README.md`

```markdown
# Security Documentation

## Purpose

This directory documents the security architecture of the Real-Time Asset Exchange platform.

Security controls cover:

- authentication
- authorization
- API security
- network isolation
- secrets
- audit logging
- data protection
- security testing

---

## Security Layers

```text
Internet
   |
   v
Ingress
   |
   v
Gateway
   |
   +--> Authentication
   +--> Rate Limiting
   +--> Correlation ID
   |
   v
Internal Services
   |
   +--> Authorization
   |
   v
Data Layer
   |
   +--> PostgreSQL
   +--> Redis
   +--> Kafka
   +--> OpenSearch
