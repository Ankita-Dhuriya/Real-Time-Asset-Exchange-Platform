-- SQL implementation placeholder: db/seeds/assets.sql
INSERT INTO assets (
    id,
    provider_id,
    name,
    asset_type,
    description,
    status
)
VALUES
(
    '30000000-0000-0000-0000-000000000001',
    '20000000-0000-0000-0000-000000000001',
    'Inspection Drone Fleet A',
    'DRONE',
    'Autonomous inspection drone fleet.',
    'ACTIVE'
),
(
    '30000000-0000-0000-0000-000000000002',
    '20000000-0000-0000-0000-000000000001',
    'Satellite Telemetry Channel A',
    'SATELLITE_CHANNEL',
    'Simulated satellite telemetry resource.',
    'ACTIVE'
),
(
    '30000000-0000-0000-0000-000000000003',
    '20000000-0000-0000-0000-000000000001',
    'Edge Compute Cluster A',
    'EDGE_COMPUTE',
    'Distributed edge compute resource.',
    'ACTIVE'
)
ON CONFLICT (id) DO NOTHING;