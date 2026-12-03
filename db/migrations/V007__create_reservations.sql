-- SQL implementation placeholder: db/migrations/V007__create_reservations.sql
CREATE TABLE IF NOT EXISTS reservations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,
    asset_id UUID NOT NULL,

    quantity BIGINT NOT NULL,

    start_time TIMESTAMPTZ NOT NULL,
    end_time TIMESTAMPTZ NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    idempotency_key VARCHAR(255),

    price_amount NUMERIC(19,4),
    currency CHAR(3),

    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT fk_reservations_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT fk_reservations_asset
        FOREIGN KEY (asset_id)
        REFERENCES assets(id),

    CONSTRAINT chk_reservations_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_reservations_time
        CHECK (end_time > start_time),

    CONSTRAINT chk_reservations_status
        CHECK (
            status IN (
                'PENDING',
                'CONFIRMED',
                'CANCELLED',
                'EXPIRED'
            )
        ),

    CONSTRAINT chk_reservations_price
        CHECK (
            price_amount IS NULL OR price_amount >= 0
        )
);