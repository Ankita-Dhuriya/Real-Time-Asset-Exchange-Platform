-- SQL implementation placeholder: db/migrations/V005__create_availability.sql
CREATE TABLE IF NOT EXISTS availability (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    asset_id UUID NOT NULL,

    start_time TIMESTAMPTZ NOT NULL,
    end_time TIMESTAMPTZ NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_availability_asset
        FOREIGN KEY (asset_id)
        REFERENCES assets(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_availability_time
        CHECK (end_time > start_time),

    CONSTRAINT chk_availability_status
        CHECK (
            status IN (
                'AVAILABLE',
                'BLOCKED',
                'MAINTENANCE',
                'EXPIRED'
            )
        )
);