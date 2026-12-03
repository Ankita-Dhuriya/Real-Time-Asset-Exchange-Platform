-- SQL implementation placeholder: db/seeds/capacity.sql
INSERT INTO capacity (
    asset_id,
    total_capacity,
    available_capacity,
    reserved_capacity
)
VALUES
(
    '30000000-0000-0000-0000-000000000001',
    100,
    100,
    0
),
(
    '30000000-0000-0000-0000-000000000002',
    50,
    50,
    0
),
(
    '30000000-0000-0000-0000-000000000003',
    1000,
    1000,
    0
)
ON CONFLICT (asset_id)
DO UPDATE SET
    total_capacity = EXCLUDED.total_capacity,
    available_capacity = EXCLUDED.available_capacity,
    reserved_capacity = EXCLUDED.reserved_capacity,
    updated_at = CURRENT_TIMESTAMP;