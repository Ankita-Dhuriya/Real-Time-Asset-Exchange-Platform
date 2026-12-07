# Authentication


---

# `docs/10-security/authentication.md`

```markdown
# Authentication

## Purpose

Authentication establishes the identity of an API caller.

---

## Architecture

```text
Client
   |
   | Bearer JWT
   v
Gateway
   |
   v
AuthenticationFilter
   |
   v
JwtValidator
   |
   v
AuthenticationContext