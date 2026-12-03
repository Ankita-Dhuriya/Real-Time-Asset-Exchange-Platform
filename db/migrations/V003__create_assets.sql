-- SQL implementation placeholder: db/migrations/V003__create_assets.sql
CREATE TABLE IF NOT EXISTS assets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    provider_id UUID NOT NULL,

    name VARCHAR(255) NOT NULL,
    asset_type VARCHAR(100) NOT NULL,

    description TEXT,

    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',

    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT fk_assets_provider
        FOREIGN KEY (provider_id)
        REFERENCES providers(id),

    CONSTRAINT chk_assets_status
        CHECK (
            status IN (
                'ACTIVE',
                'INACTIVE',
                'MAINTENANCE',
                'SUSPENDED'
            )
        )
);