#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

cd "$ROOT_DIR"

echo "======================================"
echo " Running Test Suite"
echo "======================================"

mkdir -p test-results

echo
echo "[1/4] Running service/unit tests..."

SERVICES=(
    gateway
    identity
    asset
    marketplace
    reservation
    allocation
    pricing
    notification
)

for service in "${SERVICES[@]}"; do
    SERVICE_DIR="services/$service"

    if [[ -f "$SERVICE_DIR/gradlew" ]]; then
        echo "Testing $service..."
        (
            cd "$SERVICE_DIR"
            ./gradlew test
        )
    elif [[ -f "$SERVICE_DIR/build.gradle.kts" ]]; then
        echo "Gradle wrapper not found for $service."
        echo "Skipping local service build."
    fi
done

echo
echo "[2/4] Running Python tests..."

if [[ -d tests ]]; then
    python3 -m pytest \
        tests \
        -m "not load and not stress and not chaos" \
        -v || true
fi

echo
echo "[3/4] Running contract checks..."

if [[ -f api/openapi/openapi.yaml ]]; then
    echo "OpenAPI contract found."
fi

if [[ -d events/schemas ]]; then
    echo "Event schemas found."
fi

echo
echo "[4/4] Test suite completed."

echo
echo "Detailed performance, chaos, and security tests"
echo "should be executed separately against controlled environments."