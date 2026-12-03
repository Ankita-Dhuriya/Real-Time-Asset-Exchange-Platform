-- SQL implementation placeholder: db/queries/availability-queries.sql
-- Get availability windows for an asset
SELECT
    id,
    asset_id,
    start_time,
    end_time,
    status,
    created_at,
    updated_at
FROM availability
WHERE asset_id = :asset_id
ORDER BY start_time;


-- Find availability overlapping a requested period
SELECT
    id,
    asset_id,
    start_time,
    end_time,
    status
FROM availability
WHERE asset_id = :asset_id
  AND status = 'AVAILABLE'
  AND start_time < :requested_end
  AND end_time > :requested_start
ORDER BY start_time;


-- Check whether an asset has an available window
SELECT EXISTS (
    SELECT 1
    FROM availability
    WHERE asset_id = :asset_id
      AND status = 'AVAILABLE'
      AND start_time <= :requested_start
      AND end_time >= :requested_end
) AS is_available;


-- Find assets available for a complete requested period
SELECT
    a.id,
    a.provider_id,
    a.name,
    a.asset_type
FROM assets a
JOIN availability av
    ON av.asset_id = a.id
WHERE a.status = 'ACTIVE'
  AND av.status = 'AVAILABLE'
  AND av.start_time <= :requested_start
  AND av.end_time >= :requested_end
ORDER BY a.id;