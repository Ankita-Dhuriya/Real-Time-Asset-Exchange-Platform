#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

cd "$ROOT_DIR"

POSTGRES_HOST="${POSTGRES_HOST:-localhost}"
POSTGRES_PORT="${POSTGRES_PORT:-5432}"
POSTGRES_DB="${POSTGRES_DB:-assetexchange}"
POSTGRES_USER="${POSTGRES_USER:-assetexchange}"
POSTGRES_PASSWORD="${POSTGRES_PASSWORD:-assetexchange_dev}"

export PGPASSWORD="$POSTGRES_PASSWORD"

echo "======================================"
echo " Database Seed"
echo "======================================"

command -v psql >/dev/null 2>&1 || {
    echo "psql is required."
    exit 1
}

echo "Waiting for PostgreSQL..."

until pg_isready \
    -h "$POSTGRES_HOST" \
    -p "$POSTGRES_PORT" \
    -U "$POSTGRES_USER" \
    -d "$POSTGRES_DB" >/dev/null 2>&1; do

    sleep 2
done

echo "PostgreSQL is ready."

SEED_FILES=(
    db/seeds/users.sql
    db/seeds/providers.sql
    db/seeds/assets.sql
    db/seeds/capacity.sql
    db/seeds/price_rules.sql
)

for file in "${SEED_FILES[@]}"; do

    if [[ -f "$file" ]]; then
        echo "Applying $file..."

        psql \
            -h "$POSTGRES_HOST" \
            -p "$POSTGRES_PORT" \
            -U "$POSTGRES_USER" \
            -d "$POSTGRES_DB" \
            -v ON_ERROR_STOP=1 \
            -f "$file"
    else
        echo "WARNING: $file not found."
    fi
done

echo
echo "Database seeding completed."