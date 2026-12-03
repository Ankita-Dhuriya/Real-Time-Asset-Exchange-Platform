-- SQL implementation placeholder: db/migrations/V006__create_price_rules.sql
CREATE TABLE IF NOT EXISTS price_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    asset_id UUID,
    provider_id UUID,

    rule_type VARCHAR(100) NOT NULL,

    priority INTEGER NOT NULL DEFAULT 0,

    multiplier NUMERIC(19,4),
    fixed_amount NUMERIC(19,4),

    currency CHAR(3) NOT NULL DEFAULT 'USD',

    valid_from TIMESTAMPTZ,
    valid_until TIMESTAMPTZ,

    enabled BOOLEAN NOT NULL DEFAULT TRUE,

    conditions JSONB NOT NULL DEFAULT '{}'::jsonb,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_price_rules_asset
        FOREIGN KEY (asset_id)
        REFERENCES assets(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_price_rules_provider
        FOREIGN KEY (provider_id)
        REFERENCES providers(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_price_rules_multiplier
        CHECK (
            multiplier IS NULL OR multiplier >= 0
        ),

    CONSTRAINT chk_price_rules_fixed_amount
        CHECK (
            fixed_amount IS NULL OR fixed_amount >= 0
        ),

    CONSTRAINT chk_price_rules_dates
        CHECK (
            valid_until IS NULL
            OR valid_from IS NULL
            OR valid_until > valid_from
        )
);