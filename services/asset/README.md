# Readme

# Asset Exchange Asset Service

The Asset Service manages the physical and logical assets that providers
make available through the Asset Exchange platform.

## Responsibilities

- Asset registration
- Asset retrieval
- Provider asset management
- Asset activation/deactivation
- Capacity management
- Availability management
- Asset availability queries
- Domain event generation

## Domain model

```text
                    Asset
                      |
          +-----------+-----------+
          |                       |
          v                       v
      Capacity              Availability
          |                       |
          |                       |
          +-----------+-----------+
                      |
                      v
                 Asset Search