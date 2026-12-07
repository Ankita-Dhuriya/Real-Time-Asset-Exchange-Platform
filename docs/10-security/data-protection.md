# Data Protection


---

# `docs/10-security/data-protection.md`

```markdown
# Data Protection

## Data Classification

### Public

Examples:

- public asset metadata
- public marketplace information

### Internal

Examples:

- operational metrics
- service configuration

### Confidential

Examples:

- user information
- provider information
- pricing rules
- reservations

### Highly Sensitive

Examples:

- authentication credentials
- private keys
- provider secrets
- payment credentials

---

## Protection Measures

### In Transit

Use TLS for external and sensitive internal communication.

### At Rest

Production databases, backups and object storage should use encryption at rest.

### Access

Use least-privilege service accounts and database users.

### Logging

Do not log:

- passwords
- tokens
- private keys
- payment credentials
- unnecessary personal information

---

## Payment Data

The platform's payment event contract should avoid storing raw payment-card data.

Payment integrations should use external payment providers/tokenized references where applicable.

---

## Retention

Retention should be defined by:

- legal requirements
- business requirements
- operational requirements
- security requirements

Data should not be retained indefinitely without purpose.
