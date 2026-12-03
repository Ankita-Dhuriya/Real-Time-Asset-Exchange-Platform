-- SQL implementation placeholder: db/migrations/V004__create_capacity.sql
CREATE TABLE IF NOT EXISTS capacity (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    asset_id UUID NOT NULL,

    total_capacity BIGINT NOT NULL DEFAULT 0,
    available_capacity BIGINT NOT NULL DEFAULT 0,
    reserved_capacity BIGINT NOT NULL DEFAULT 0,

    version BIGINT NOT NULL DEFAULT 0,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_capacity_asset
        UNIQUE (asset_id),

    CONSTRAINT fk_capacity_asset
        FOREIGN KEY (asset_id)
        REFERENCES assets(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_capacity_total
        CHECK (total_capacity >= 0),

    CONSTRAINT chk_capacity_available
        CHECK (available_capacity >= 0),

    CONSTRAINT chk_capacity_reserved
        CHECK (reserved_capacity >= 0),

    CONSTRAINT chk_capacity_consistency
        CHECK (
            available_capacity + reserved_capacity <= total_capacity
        )
);