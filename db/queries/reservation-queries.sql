-- SQL implementation placeholder: db/queries/reservation-queries.sql
-- Get reservation by ID
SELECT
    r.id,
    r.user_id,
    r.asset_id,
    r.quantity,
    r.start_time,
    r.end_time,
    r.status,
    r.price_amount,
    r.currency,
    r.metadata,
    r.created_at,
    r.updated_at,
    r.version
FROM reservations r
WHERE r.id = :reservation_id;


-- Get reservations for a user
SELECT
    r.id,
    r.asset_id,
    r.quantity,
    r.start_time,
    r.end_time,
    r.status,
    r.price_amount,
    r.currency,
    r.created_at
FROM reservations r
WHERE r.user_id = :user_id
ORDER BY r.created_at DESC
LIMIT :limit_value
OFFSET :offset_value;


-- Find active reservations for an asset
SELECT
    r.id,
    r.user_id,
    r.asset_id,
    r.quantity,
    r.start_time,
    r.end_time,
    r.status
FROM reservations r
WHERE r.asset_id = :asset_id
  AND r.status IN ('PENDING', 'CONFIRMED')
  AND r.start_time < :requested_end
  AND r.end_time > :requested_start
ORDER BY r.start_time;


-- Find an existing reservation by idempotency key
SELECT
    r.*
FROM reservations r
WHERE r.idempotency_key = :idempotency_key;


-- Lock reservations associated with an asset and period
SELECT
    r.id,
    r.quantity,
    r.status
FROM reservations r
WHERE r.asset_id = :asset_id
  AND r.status IN ('PENDING', 'CONFIRMED')
  AND r.start_time < :requested_end
  AND r.end_time > :requested_start
FOR UPDATE;


-- Confirm a reservation
UPDATE reservations
SET
    status = 'CONFIRMED',
    updated_at = CURRENT_TIMESTAMP,
    version = version + 1
WHERE id = :reservation_id
  AND status = 'PENDING'
  AND version = :expected_version;


-- Cancel a reservation
UPDATE reservations
SET
    status = 'CANCELLED',
    updated_at = CURRENT_TIMESTAMP,
    version = version + 1
WHERE id = :reservation_id
  AND status IN ('PENDING', 'CONFIRMED')
  AND version = :expected_version;


-- Expire a reservation
UPDATE reservations
SET
    status = 'EXPIRED',
    updated_at = CURRENT_TIMESTAMP,
    version = version + 1
WHERE id = :reservation_id
  AND status = 'PENDING'
  AND end_time <= CURRENT_TIMESTAMP;