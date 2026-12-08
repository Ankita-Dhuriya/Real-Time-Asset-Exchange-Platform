#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

cd "$ROOT_DIR"

OPENAPI_FILE="api/openapi/openapi.yaml"
OUTPUT_DIR="docs/generated/api"

echo "======================================"
echo " API Documentation Generation"
echo "======================================"

if [[ ! -f "$OPENAPI_FILE" ]]; then
    echo "OpenAPI specification not found:"
    echo "$OPENAPI_FILE"
    exit 1
fi

mkdir -p "$OUTPUT_DIR"

if command -v npx >/dev/null 2>&1; then

    echo "Generating static HTML documentation..."

    npx --yes @redocly/cli build-docs \
        "$OPENAPI_FILE" \
        -o "$OUTPUT_DIR/index.html"

    echo
    echo "Documentation generated:"
    echo "$OUTPUT_DIR/index.html"

else

    echo "Node.js/npx not installed."
    echo
    echo "Install Node.js and rerun this script."
    echo "The OpenAPI specification remains available at:"
    echo "$OPENAPI_FILE"
fi