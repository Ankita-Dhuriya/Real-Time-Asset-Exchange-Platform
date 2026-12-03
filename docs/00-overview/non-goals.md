# Non-Goals

The following are intentionally outside the initial product scope.

## 1. Universal Payment Processing

The platform defines a payment event contract but does not implement a
complete payment processor.

Integration with a payment provider can be added later.

## 2. Physical Provider Operations

The system does not directly operate physical equipment.

Provider adapters represent the integration boundary.

## 3. Autonomous AI Decision Making

AI does not have authority to bypass:

- capacity constraints
- authorization
- reservation state machines
- financial controls
- provider contracts

## 4. Consumer Social Features

The initial platform does not include:

- social profiles
- reviews
- messaging between customers
- social feeds
- community forums

## 5. Full Accounting System

The platform does not replace an enterprise accounting or ERP system.

## 6. Universal Asset Taxonomy

The system supports extensible asset types but does not attempt to model
every physical asset category in the initial version.

## 7. Guaranteed Real-Time Global Consistency

The marketplace may contain eventually consistent search data.

Transactional reservation correctness is the stronger consistency boundary.

## 8. Unlimited Geographic Optimization

Advanced multi-region optimization and global traffic routing are future
capabilities.

## 9. Production ML Training Infrastructure

The forecasting service demonstrates the AI boundary and inference
workflow. A complete enterprise ML platform is outside the initial scope.

## 10. Full Mobile Applications

The APIs can support mobile clients, but native mobile applications are not
part of the initial project.