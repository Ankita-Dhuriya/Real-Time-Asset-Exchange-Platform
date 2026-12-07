# Readme

# Simulator Core

The Simulator Core generates realistic application traffic and failure
conditions for the distributed platform.

It is designed to exercise:

- API request generation
- User and asset generation
- Event generation
- Normal traffic
- Peak traffic
- Burst traffic
- Duplicate events
- Network latency
- Dependency failures
- Database failures
- Scenario execution
- Metrics collection
- Result export

## Architecture

```text
Scenario
   |
   v
ScenarioRunner
   |
   +-------------------+
   |                   |
   v                   v
Generators          Traffic Models
   |                   |
   +---------+---------+
             |
             v
          Client
             |
             v
       System Under Test
             |
             v
          Metrics
             |
             v
        Result Export