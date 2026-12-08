#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

cd "$ROOT_DIR"

API_BASE_URL="${API_BASE_URL:-http://localhost:8080}"

USERS="${USERS:-100}"
SPAWN_RATE="${SPAWN_RATE:-10}"
DURATION="${DURATION:-2m}"

TEST_FILE="${1:-tests/load/marketplace-load-test.py}"

echo "======================================"
echo " Load Test"
echo "======================================"

echo "Target:     $API_BASE_URL"
echo "Users:      $USERS"
echo "Spawn rate: $SPAWN_RATE"
echo "Duration:   $DURATION"
echo "Test:       $TEST_FILE"

command -v locust >/dev/null 2>&1 || {
    echo "Locust is not installed."
    echo "Install it with:"
    echo "  pip install locust"
    exit 1
}

API_BASE_URL="$API_BASE_URL" \
locust \
    -f "$TEST_FILE" \
    --host "$API_BASE_URL" \
    --headless \
    --users "$USERS" \
    --spawn-rate "$SPAWN_RATE" \
    --run-time "$DURATION" \
    --html "test-results/load-report.html"

echo
echo "Load test completed."
echo "Report: test-results/load-report.html"