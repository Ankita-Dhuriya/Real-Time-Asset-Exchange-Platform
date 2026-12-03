-- SQL implementation placeholder: db/migrations/V012__create_indexes.sql
-- Users
CREATE INDEX IF NOT EXISTS idx_users_status
    ON users(status);

-- Providers
CREATE INDEX IF NOT EXISTS idx_providers_user_id
    ON providers(user_id);

CREATE INDEX IF NOT EXISTS idx_providers_status
    ON providers(status);

-- Assets
CREATE INDEX IF NOT EXISTS idx_assets_provider_id
    ON assets(provider_id);

CREATE INDEX IF NOT EXISTS idx_assets_type_status
    ON assets(asset_type, status);

CREATE INDEX IF NOT EXISTS idx_assets_status
    ON assets(status);

-- Capacity
CREATE INDEX IF NOT EXISTS idx_capacity_asset_id
    ON capacity(asset_id);

-- Availability
CREATE INDEX IF NOT EXISTS idx_availability_asset_time
    ON availability(asset_id, start_time, end_time);

CREATE INDEX IF NOT EXISTS idx_availability_status
    ON availability(status);

-- Pricing
CREATE INDEX IF NOT EXISTS idx_price_rules_asset
    ON price_rules(asset_id);

CREATE INDEX IF NOT EXISTS idx_price_rules_provider
    ON price_rules(provider_id);

CREATE INDEX IF NOT EXISTS idx_price_rules_active
    ON price_rules(enabled, valid_from, valid_until);

-- Reservations
CREATE INDEX IF NOT EXISTS idx_reservations_user
    ON reservations(user_id);

CREATE INDEX IF NOT EXISTS idx_reservations_asset
    ON reservations(asset_id);

CREATE INDEX IF NOT EXISTS idx_reservations_asset_time
    ON reservations(asset_id, start_time, end_time);

CREATE INDEX IF NOT EXISTS idx_reservations_status
    ON reservations(status);

CREATE INDEX IF NOT EXISTS idx_reservations_created_at
    ON reservations(created_at);

CREATE UNIQUE INDEX IF NOT EXISTS uq_reservations_idempotency
    ON reservations(idempotency_key)
    WHERE idempotency_key IS NOT NULL;

-- Allocations
CREATE INDEX IF NOT EXISTS idx_allocations_reservation
    ON allocations(reservation_id);

CREATE INDEX IF NOT EXISTS idx_allocations_asset
    ON allocations(asset_id);

CREATE INDEX IF NOT EXISTS idx_allocations_provider
    ON allocations(provider_id);

CREATE INDEX IF NOT EXISTS idx_allocations_status
    ON allocations(status);

CREATE INDEX IF NOT EXISTS idx_allocations_provider_reference
    ON allocations(provider_reference);

-- Idempotency
CREATE INDEX IF NOT EXISTS idx_idempotency_expires
    ON idempotency_keys(expires_at);

CREATE INDEX IF NOT EXISTS idx_idempotency_resource
    ON idempotency_keys(resource_type, resource_id);

-- Audit
CREATE INDEX IF NOT EXISTS idx_audit_entity
    ON audit_events(entity_type, entity_id);

CREATE INDEX IF NOT EXISTS idx_audit_actor
    ON audit_events(actor_user_id);

CREATE INDEX IF NOT EXISTS idx_audit_occurred_at
    ON audit_events(occurred_at);

CREATE INDEX IF NOT EXISTS idx_audit_correlation
    ON audit_events(correlation_id);