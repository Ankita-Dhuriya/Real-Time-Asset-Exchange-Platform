#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

cd "$ROOT_DIR"

SCENARIO="${1:-scenarios/normal.json}"

echo "======================================"
echo " Asset Exchange Simulator"
echo "======================================"

if [[ ! -f "$SCENARIO" ]]; then
    echo "Scenario not found: $SCENARIO"
    exit 1
fi

echo "Scenario: $SCENARIO"

if [[ ! -d apps/simulator ]]; then
    echo "Simulator directory not found."
    exit 1
fi

cd apps/simulator

if [[ -f .venv/bin/activate ]]; then
    source .venv/bin/activate
fi

if [[ -f pyproject.toml ]]; then
    python3 -m pip install -e . >/dev/null
fi

python3 -m simulator.main \
    --scenario "../../$SCENARIO"

echo
echo "Simulator completed."