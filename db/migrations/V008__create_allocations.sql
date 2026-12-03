-- SQL implementation placeholder: db/migrations/V008__create_allocations.sql
CREATE TABLE IF NOT EXISTS allocations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    reservation_id UUID NOT NULL,
    asset_id UUID NOT NULL,
    provider_id UUID NOT NULL,

    resource_id VARCHAR(255),

    quantity BIGINT NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    provider_reference VARCHAR(255),

    failure_reason TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT fk_allocations_reservation
        FOREIGN KEY (reservation_id)
        REFERENCES reservations(id),

    CONSTRAINT fk_allocations_asset
        FOREIGN KEY (asset_id)
        REFERENCES assets(id),

    CONSTRAINT fk_allocations_provider
        FOREIGN KEY (provider_id)
        REFERENCES providers(id),

    CONSTRAINT chk_allocations_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_allocations_status
        CHECK (
            status IN (
                'PENDING',
                'ALLOCATED',
                'FAILED',
                'CANCELLED',
                'COMPLETED'
            )
        )
);