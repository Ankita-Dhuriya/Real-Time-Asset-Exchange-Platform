-- SQL implementation placeholder: db/queries/asset-queries.sql
-- Get an asset by ID
SELECT
    a.id,
    a.provider_id,
    a.name,
    a.asset_type,
    a.description,
    a.status,
    a.metadata,
    a.created_at,
    a.updated_at,
    a.version
FROM assets a
WHERE a.id = :asset_id;


-- Get all active assets
SELECT
    a.id,
    a.provider_id,
    a.name,
    a.asset_type,
    a.description,
    a.status
FROM assets a
WHERE a.status = 'ACTIVE'
ORDER BY a.created_at DESC;


-- Get assets for a provider
SELECT
    a.id,
    a.provider_id,
    a.name,
    a.asset_type,
    a.status,
    a.created_at
FROM assets a
WHERE a.provider_id = :provider_id
ORDER BY a.created_at DESC;


-- Search assets
SELECT
    a.id,
    a.provider_id,
    a.name,
    a.asset_type,
    a.status
FROM assets a
WHERE a.status = 'ACTIVE'
  AND (
      :asset_type IS NULL
      OR a.asset_type = :asset_type
  )
  AND (
      :provider_id IS NULL
      OR a.provider_id = :provider_id
  )
ORDER BY a.created_at DESC
LIMIT :limit_value
OFFSET :offset_value;


-- Update asset status with optimistic locking
UPDATE assets
SET
    status = :status,
    updated_at = CURRENT_TIMESTAMP,
    version = version + 1
WHERE id = :asset_id
  AND version = :expected_version;