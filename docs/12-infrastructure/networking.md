# Networking


---

# `docs/12-infrastructure/networking.md`

```markdown
# Networking

## Network Flow

```text
Internet
   |
   v
Load Balancer
   |
   v
Ingress
   |
   v
Gateway
   |
   v
Internal Services
   |
   +--> PostgreSQL
   +--> Kafka
   +--> Redis
   +--> OpenSearch