# Sequence Diagrams


---

# `docs/08-workflows/sequence-diagrams.md`

```markdown
# Sequence Diagrams

## Asset Registration

```text
Provider      Gateway       Asset       PostgreSQL       Kafka      Marketplace
   |             |            |             |              |             |
   | POST Asset  |            |             |              |             |
   |------------>|            |             |              |             |
   |             |----------->|             |              |             |
   |             |            |--validate--->|              |             |
   |             |            |--insert----->|              |             |
   |             |            |--outbox----->|              |             |
   |             |            |<---commit----|              |             |
   |             |<-----------|             |              |             |
   |<------------|            |             |              |             |
   |             |            |             |----publish--->|             |
   |             |            |             |              |--event------>|
