# Trust Boundaries

# Trust Boundaries

## 1. Purpose

This document defines trust boundaries for the Real-Time Asset Exchange
platform.

The platform handles asset information, marketplace searches, reservations,
allocations, user identities, and asynchronous events. Each interaction
between users, services, infrastructure components, and external systems
must have an explicit security policy.

The objective is to ensure that no request, service, message, or data source
is trusted solely because it originates from inside the system.

## 2. Security Principles

The platform follows these principles:

- Zero implicit trust between services.
- Least-privilege access.
- Explicit authentication and authorization.
- Validation at service boundaries.
- Server-side enforcement of business permissions.
- Isolation of tenant-owned data where multitenancy is implemented.
- Secure handling of credentials and sensitive configuration.
- Defense in depth.
- Auditable security-sensitive operations.
- Fail-secure behavior when authorization cannot be established.

Security controls must be implemented and tested at the appropriate
boundaries rather than relying exclusively on gateway-level protection.

## 3. Trust Zones

### 3.1 External Clients

External clients include web applications, API consumers, automation tools,
and other systems calling the platform.

Treat all client-supplied values as untrusted, including:

- User identifiers.
- Tenant identifiers.
- Asset identifiers.
- Reservation identifiers.
- Requested prices and quantities.
- Role names and permission claims.
- Pagination and filtering parameters.
- Idempotency keys.
- Request headers and metadata.

Clients must not be allowed to determine authoritative prices, permissions,
reservation states, or capacity values by submitting arbitrary values.

### 3.2 API Gateway

The gateway is an entry point for routing and cross-cutting request controls.

Depending on the implemented configuration, it may enforce:

- Authentication.
- Request-size limits.
- Rate limiting.
- Correlation identifiers.
- Request validation.
- CORS policies.
- Routing restrictions.
- Security headers.

Gateway validation does not remove the need for authorization and domain
validation inside services.

Internal endpoints must not become publicly accessible simply because they
are normally called through the gateway.

### 3.3 Application Services

Each service is responsible for protecting its own business operations.

For example:

- The asset service validates asset operations.
- The reservation service validates reservation state transitions.
- The allocation service validates assignment eligibility.
- The identity service manages identity-related operations according to its
  documented responsibilities.
- The marketplace service applies access and visibility rules to search.

Services must authenticate or otherwise verify trusted callers according to
the chosen service-to-service security model.

Do not treat network location alone as sufficient proof of identity.

### 3.4 Databases

Databases are trusted infrastructure components, but not every application
component should have unrestricted access to them.

Apply:

- Restricted database accounts.
- Least-privilege grants.
- Network-level access restrictions.
- Encrypted connections where required.
- Protected credentials.
- Auditing for sensitive administrative operations.
- Tested backup and restoration procedures.

A service should normally modify its own authoritative data through its
designated persistence layer instead of directly changing another service's
tables.

### 3.5 Message Broker

Kafka messages may originate from application services, replay processes,
test generators, or administrative tools.

Consumers must not trust message contents solely because a message arrived
through the broker.

Validate:

- Event schema and version.
- Required fields.
- Event identity.
- Producer or source expectations where supported.
- Aggregate identifiers.
- Tenant context where applicable.
- Domain-state transition rules.

Broker permissions should restrict which principals can publish to or consume
from each topic.

### 3.6 Cache and Search Infrastructure

Redis and OpenSearch should be treated as supporting infrastructure unless
the architecture explicitly defines another authority.

Cached data and search documents may be stale, incomplete, or malformed.

Neither cache entries nor search results should independently authorize a
reservation or override authoritative business rules.

Restrict administrative access and protect sensitive data stored in these
systems.

### 3.7 External Integrations

External providers are separate trust domains.

Validate their responses, apply bounded timeouts, protect credentials, and
handle failures without assuming that a remote operation did or did not
complete unless its contract establishes that outcome.

External callbacks and webhooks must be authenticated and validated using
the supported integration mechanism.

## 4. Authentication Boundaries

Authentication establishes the identity or calling principal associated
with a request.

Depending on the architecture, authentication may use signed access tokens,
service credentials, or another approved mechanism.

Required controls include:

- Signature and issuer validation where signed tokens are used.
- Audience and expiration validation.
- Secure credential storage and rotation.
- Rejection of malformed or expired credentials.
- Separation of user identity from service identity.
- Protection against token leakage.
- Avoidance of credentials in logs and URLs.

The precise mechanism must match the repository's actual identity and
gateway implementation.

## 5. Authorization Boundaries

Authorization determines whether an authenticated principal may perform
a particular action on a particular resource.

Authorization decisions should consider the applicable combination of:

- Principal identity.
- Role or permission.
- Tenant scope.
- Resource ownership.
- Resource lifecycle state.
- Requested operation.
- Business policy.

Examples include:

- Creating an asset.
- Publishing an asset.
- Viewing restricted asset information.
- Creating a reservation.
- Cancelling another user's reservation.
- Performing an allocation.
- Modifying tenant configuration.
- Accessing administrative endpoints.

Never trust a client-supplied role or tenant identifier without verifying
it against the authenticated principal and the applicable policy.

## 6. Tenant Isolation

If the platform supports multiple tenants, tenant isolation must be enforced
throughout the request and data lifecycle.

Controls should include:

1. Establishing tenant context from a trusted source.
2. Validating the caller's permission to access that tenant.
3. Applying tenant constraints to database operations.
4. Preserving tenant context in asynchronous workflows where required.
5. Preventing cross-tenant access through search filters and caches.
6. Including tenant scope in relevant authorization and audit decisions.
7. Testing attempts to access resources belonging to another tenant.

A tenant identifier in a request body or query parameter is not sufficient
evidence of authorization.

If tenant isolation is not implemented, document that limitation explicitly
rather than claiming tenant-level guarantees.

## 7. Event and Message Trust

Events must be validated before they influence application state.

Consumers should:

- Reject malformed payloads.
- Validate supported schema versions.
- Enforce expected aggregate and tenant relationships.
- Apply domain transition rules.
- Handle duplicate delivery safely.
- Avoid executing arbitrary commands embedded in event data.
- Avoid logging sensitive payload fields unnecessarily.

Replay tools and administrative publishers require explicit authorization
because replaying an event may trigger business side effects.

## 8. Secrets and Sensitive Data

Secrets include database passwords, signing keys, API credentials, broker
credentials, and other confidential configuration.

Requirements:

- Do not commit real secrets to source control.
- Do not place secrets in container images.
- Do not print credentials in logs.
- Restrict access to secret-management systems.
- Rotate credentials according to the applicable policy.
- Use non-production credentials in development and test environments.
- Review sensitive fields in events, logs, and API responses.

Use environment-specific configuration and an approved secret-delivery
mechanism.

## 9. Administrative Operations

Administrative actions may affect users, assets, reservations, access
policies, or system configuration.

Apply stronger controls where appropriate:

- Explicit administrative permissions.
- Audit records.
- Validation of the target resource.
- Separation of duties for high-impact changes.
- Confirmation procedures for destructive actions.
- Restricted access to operational tooling.
- Documented recovery procedures.

Administrative privileges should not be granted automatically to ordinary
application users.

## 10. Security Failure Behavior

Security-sensitive operations must fail securely.

Examples:

- Invalid credentials must not grant partial access.
- Authorization-service failures must not silently bypass authorization.
- Invalid event signatures, where signatures are used, must be rejected.
- Malformed event data must not be applied to authoritative state.
- Tenant context that cannot be established safely must not default to a
  privileged tenant.
- Missing security configuration must not silently disable required controls.

Error responses should reveal enough information for clients to act without
exposing secrets or unnecessary internal details.

## 11. Security Testing

Test at least:

- Missing, malformed, expired, and invalid credentials.
- Unauthorized resource access.
- Privilege escalation attempts.
- Cross-tenant resource access where applicable.
- Forged or malformed event payloads.
- Unauthorized administrative operations.
- Secret leakage in logs and responses.
- Direct access to internal endpoints.
- Replayed commands and events.
- Unsafe default configuration.

Include negative tests as well as successful authentication and authorization
tests.

## 12. Related Documentation

- `../04-api/api-conventions.md`
- `../04-api/error-model.md`
- `../05-events/delivery-semantics.md`
- `../05-events/event-failure-handling.md`
- `../06-data/data-ownership.md`
- `../09-reliability/chaos-testing.md`
- `../11-observability/incident-response.md`
- `../12-infrastructure/secrets-and-config.md`
- `../18-validation/security-boundary-matrix.md`

## 13. Implementation Status

This document defines the intended security boundaries and required controls.
Verify each control against the actual gateway configuration, identity
implementation, service authorization logic, database permissions, broker
ACLs, deployment manifests, and automated security tests.

Do not claim that a security control is implemented solely because it is
documented here.