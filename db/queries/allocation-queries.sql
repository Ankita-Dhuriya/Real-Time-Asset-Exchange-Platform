-- SQL implementation placeholder: db/queries/allocation-queries.sql
-- Get allocation by ID
SELECT
    a.id,
    a.reservation_id,
    a.asset_id,
    a.provider_id,
    a.resource_id,
    a.quantity,
    a.status,
    a.provider_reference,
    a.failure_reason,
    a.created_at,
    a.updated_at,
    a.version
FROM allocations a
WHERE a.id = :allocation_id;


-- Find allocation for a reservation
SELECT
    a.id,
    a.reservation_id,
    a.asset_id,
    a.provider_id,
    a.resource_id,
    a.quantity,
    a.status,
    a.provider_reference,
    a.failure_reason
FROM allocations a
WHERE a.reservation_id = :reservation_id
ORDER BY a.created_at DESC;


-- Find allocations by provider
SELECT
    a.id,
    a.reservation_id,
    a.asset_id,
    a.resource_id,
    a.quantity,
    a.status,
    a.provider_reference
FROM allocations a
WHERE a.provider_id = :provider_id
ORDER BY a.created_at DESC;


-- Find allocations requiring reconciliation
SELECT
    a.id,
    a.reservation_id,
    a.provider_id,
    a.provider_reference,
    a.status,
    a.updated_at
FROM allocations a
WHERE a.status = 'ALLOCATED'
  AND a.provider_reference IS NOT NULL
ORDER BY a.updated_at
LIMIT :batch_size
FOR UPDATE SKIP LOCKED;


-- Mark allocation as completed
UPDATE allocations
SET
    status = 'COMPLETED',
    updated_at = CURRENT_TIMESTAMP,
    version = version + 1
WHERE id = :allocation_id
  AND status = 'ALLOCATED'
  AND version = :expected_version;


-- Mark allocation as failed
UPDATE allocations
SET
    status = 'FAILED',
    failure_reason = :failure_reason,
    updated_at = CURRENT_TIMESTAMP,
    version = version + 1
WHERE id = :allocation_id
  AND status = 'PENDING'
  AND version = :expected_version;