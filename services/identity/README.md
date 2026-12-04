# Readme

# Asset Exchange Identity Service

The Identity Service manages authentication, users, and roles for the
Asset Exchange platform.

## Responsibilities

- User registration
- Password hashing
- User authentication
- Access token generation
- Token validation
- User lookup
- Role management
- Account activation state

## Architecture

```text
                    Client
                      |
                      v
              +---------------+
              |    Gateway    |
              +-------+-------+
                      |
                      v
              +---------------+
              |   Identity    |
              |    Service    |
              +-------+-------+
                      |
          +-----------+-----------+
          |                       |
          v                       v
    Authentication            User Service
          |                       |
          +-----------+-----------+
                      |
                      v
                User Repository