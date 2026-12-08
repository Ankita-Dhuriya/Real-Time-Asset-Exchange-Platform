#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

cd "$ROOT_DIR"

echo "Starting Real-Time Asset Exchange..."

if [[ ! -f .env ]]; then
    echo ".env not found."
    echo "Run ./scripts/setup.sh first."
    exit 1
fi

if [[ -f infra/docker/docker-compose.yml ]]; then
    docker compose \
        -f infra/docker/docker-compose.yml \
        --env-file .env \
        up -d
else
    echo "Docker Compose file not found at:"
    echo "infra/docker/docker-compose.yml"
    echo
    echo "Starting available infrastructure/services manually is required."
    exit 1
fi

echo
echo "Waiting for infrastructure..."

sleep 10

echo
echo "Running container status check..."

docker compose \
    -f infra/docker/docker-compose.yml \
    ps

echo
echo "Local environment started."
echo
echo "Gateway:"
echo "  http://localhost:8080"
echo
echo "Useful infrastructure:"
echo "  PostgreSQL: localhost:5432"
echo "  Redis:      localhost:6379"
echo "  Kafka:      localhost:9092"
echo "  OpenSearch: localhost:9200"