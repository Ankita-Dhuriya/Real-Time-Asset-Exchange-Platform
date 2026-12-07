# Readme

# Pricing Service

The Pricing Service calculates prices for asset reservations.

It supports:

- Base pricing
- Demand-based pricing
- Time-based pricing
- Provider-specific pricing
- Dynamic pricing
- Price quotes
- Rule composition
- Pricing explanations

## Pricing architecture

```text
             Pricing Request
                    │
                    ▼
             PricingContext
                    │
                    ▼
             PricingService
                    │
          ┌─────────┼─────────┐
          ▼         ▼         ▼
       BaseRule  DemandRule  TimeRule
          │         │         │
          └─────────┼─────────┘
                    ▼
             Provider Rule
                    │
                    ▼
              Final Price