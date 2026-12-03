-- SQL implementation placeholder: db/migrations/V002__create_providers.sql
CREATE TABLE IF NOT EXISTS providers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,

    name VARCHAR(200) NOT NULL,
    description TEXT,

    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',

    contact_email VARCHAR(320),
    contact_phone VARCHAR(50),

    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_providers_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT chk_providers_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED'))
);