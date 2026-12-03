-- SQL implementation placeholder: db/migrations/V011__create_audit_events.sql
CREATE TABLE IF NOT EXISTS audit_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    event_type VARCHAR(100) NOT NULL,

    actor_user_id UUID,

    entity_type VARCHAR(100) NOT NULL,
    entity_id UUID,

    correlation_id VARCHAR(255),
    causation_id VARCHAR(255),

    action VARCHAR(100) NOT NULL,

    before_state JSONB,
    after_state JSONB,

    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,

    occurred_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_audit_actor
        FOREIGN KEY (actor_user_id)
        REFERENCES users(id)
);