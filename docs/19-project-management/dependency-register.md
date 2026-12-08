# Dependency Register


---

## `docs/19-project-management/dependency-register.md`

```markdown
# Dependency Register

## 1. Purpose

The dependency register identifies relationships where one project activity cannot safely complete without another capability, decision, system, or external dependency.

---

## 2. Dependency Categories

- Product
- Technical
- Data
- Infrastructure
- External
- Security
- Operational
- Organizational

---

## 3. Dependency Register

| ID | Dependency | Dependent Work | Type | Impact | Mitigation |
|---|---|---|---|---|---|
| DEP-001 | Requirements | Architecture | Product | High | Baseline requirements first |
| DEP-002 | Architecture | Service implementation | Technical | High | Architecture review |
| DEP-003 | Asset/Capacity | Reservation | Technical | Critical | Implement capacity model first |
| DEP-004 | Reservation | Allocation | Technical | High | Stable reservation events |
| DEP-005 | Event contracts | Kafka consumers | Technical | High | Version contracts |
| DEP-006 | PostgreSQL | Reservation | Infrastructure | Critical | DB health/recovery plan |
| DEP-007 | Kafka | Async processing | Infrastructure | High | Retry/DLQ/outbox |
| DEP-008 | OpenSearch | Marketplace | Infrastructure | Medium | Rebuildable projection |
| DEP-009 | Redis | Search/cache | Infrastructure | Medium | Authoritative fallback |
| DEP-010 | Provider API | Allocation | External | High | Adapter + timeout + reconciliation |
| DEP-011 | Identity | Protected APIs | Security | High | Authentication boundary |
| DEP-012 | Observability | Operations | Operational | Medium | Instrument early |
| DEP-013 | Test environment | Integration tests | Infrastructure | High | Isolated environment |
| DEP-014 | AI event data | Forecasting | Data | Medium | Data validation |
| DEP-015 | Container build | Kubernetes deployment | Technical | High | Build validation |
| DEP-016 | Terraform | Infrastructure provisioning | Infrastructure | High | Plan/validate before apply |
| DEP-017 | Secrets | Deployment | Security | High | External secret management |
| DEP-018 | Certificates | Production ingress | Security | High | Complete certificate setup |
| DEP-019 | Outbox implementation | Reliable events | Technical | High | Implement before production |
| DEP-020 | CI provider | Automated pipeline | Operational | Medium | Add provider-specific workflow |

---

## 4. Critical Dependencies

The most important dependency chain is:

```text
Asset
  ↓
Capacity
  ↓
Reservation
  ↓
Reservation Event
  ↓
Allocation
  ↓
Provider