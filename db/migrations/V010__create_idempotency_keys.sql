-- SQL implementation placeholder: db/migrations/V010__create_idempotency_keys.sql
CREATE TABLE IF NOT EXISTS idempotency_keys (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    idempotency_key VARCHAR(255) NOT NULL,
    scope VARCHAR(100) NOT NULL,

    request_hash VARCHAR(128) NOT NULL,

    response_status INTEGER,
    response_body JSONB,

    resource_type VARCHAR(100),
    resource_id UUID,

    status VARCHAR(30) NOT NULL DEFAULT 'PROCESSING',

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMPTZ,
    expires_at TIMESTAMPTZ,

    CONSTRAINT uq_idempotency_scope_key
        UNIQUE (scope, idempotency_key),

    CONSTRAINT chk_idempotency_status
        CHECK (
            status IN (
                'PROCESSING',
                'COMPLETED',
                'FAILED'
            )
        )
);