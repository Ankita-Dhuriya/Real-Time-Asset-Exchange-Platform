#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

cd "$ROOT_DIR"

COMPOSE_FILE="infra/docker/docker-compose.yml"

if [[ ! -f "$COMPOSE_FILE" ]]; then
    echo "Docker Compose file not found."
    exit 1
fi

echo "Stopping local environment..."

docker compose \
    -f "$COMPOSE_FILE" \
    down

echo
echo "Local environment stopped."
echo
echo "Volumes were preserved."
echo "Use 'docker compose down -v' if you intentionally"
echo "want to delete local database/cache volumes."