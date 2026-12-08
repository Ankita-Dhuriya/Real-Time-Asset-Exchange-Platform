#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

cd "$ROOT_DIR"

echo "======================================"
echo " Real-Time Asset Exchange Setup"
echo "======================================"

command -v docker >/dev/null 2>&1 || {
    echo "Docker is required."
    exit 1
}

command -v docker compose >/dev/null 2>&1 || {
    echo "Docker Compose is required."
    exit 1
}

if command -v java >/dev/null 2>&1; then
    echo "Java: $(java -version 2>&1 | head -n 1)"
else
    echo "WARNING: Java is not installed."
fi

if command -v python3 >/dev/null 2>&1; then
    echo "Python: $(python3 --version)"
else
    echo "WARNING: Python 3 is not installed."
fi

echo
echo "Creating local environment file..."

if [[ ! -f .env ]]; then
    cat > .env <<'EOF'
POSTGRES_DB=assetexchange
POSTGRES_USER=assetexchange
POSTGRES_PASSWORD=assetexchange_dev

REDIS_HOST=localhost
REDIS_PORT=6379

KAFKA_BOOTSTRAP_SERVERS=localhost:9092

OPENSEARCH_URL=http://localhost:9200

API_BASE_URL=http://localhost:8080
EOF

    echo ".env created."
else
    echo ".env already exists."
fi

echo
echo "Creating local directories..."

mkdir -p \
    logs \
    tmp \
    test-results \
    reports

echo
echo "Installing Python test dependencies..."

if [[ -f tests/requirements.txt ]]; then
    python3 -m pip install \
        -r tests/requirements.txt
else
    python3 -m pip install \
        locust \
        requests \
        pytest
fi

echo
echo "Setup completed."
echo
echo "Next step:"
echo "  ./scripts/start-local.sh"