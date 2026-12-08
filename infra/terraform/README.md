# Readme

# Real-Time Asset Exchange — Terraform Infrastructure

This directory contains the infrastructure-as-code foundation for the
Real-Time Asset Exchange platform.

## Architecture

The infrastructure is designed for AWS and is split into reusable modules.

```text
                         Internet
                            |
                            v
                    +---------------+
                    | AWS VPC        |
                    | Public/Private |
                    | Subnets        |
                    +-------+-------+
                            |
              +-------------+-------------+
              |             |             |
              v             v             v
           RDS          Redis/Cache    Kafka/MSK
       PostgreSQL        ElastiCache
              |
              v
        Application Data

                    +----------------+
                    | OpenSearch     |
                    | Marketplace    |
                    | Discovery      |
                    +----------------+

                    +----------------+
                    | Kubernetes     |
                    | / EKS          |
                    | [PLACEHOLDER]  |
                    +----------------+