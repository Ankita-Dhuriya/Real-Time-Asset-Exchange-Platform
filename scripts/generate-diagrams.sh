#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

cd "$ROOT_DIR"

OUTPUT_DIR="docs/generated/diagrams"

mkdir -p "$OUTPUT_DIR"

echo "======================================"
echo " Architecture Diagram Generation"
echo "======================================"

if ! command -v dot >/dev/null 2>&1; then
    echo "Graphviz 'dot' is not installed."
    echo "Install Graphviz and rerun."
    exit 1
fi

if [[ -d docs/architecture ]]; then

    found=0

    while IFS= read -r diagram; do

        found=1

        filename="$(
            basename "$diagram" .dot
        )"

        echo "Generating $filename..."

        dot \
            -Tpng \
            "$diagram" \
            -o "$OUTPUT_DIR/$filename.png"

        dot \
            -Tsvg \
            "$diagram" \
            -o "$OUTPUT_DIR/$filename.svg"

    done < <(
        find docs/architecture \
            -type f \
            -name "*.dot"
    )

    if [[ "$found" -eq 0 ]]; then
        echo "No Graphviz diagrams found."
    fi

else

    echo "docs/architecture does not exist yet."
    echo "No diagrams generated."

fi

echo
echo "Diagram generation completed."