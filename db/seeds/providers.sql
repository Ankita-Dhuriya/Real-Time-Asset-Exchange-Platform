-- SQL implementation placeholder: db/seeds/providers.sql
INSERT INTO providers (
    id,
    user_id,
    name,
    description,
    status,
    contact_email
)
VALUES
(
    '20000000-0000-0000-0000-000000000001',
    '10000000-0000-0000-0000-000000000002',
    'Demo Autonomous Systems',
    'Demo provider for autonomous asset infrastructure.',
    'ACTIVE',
    'provider1@assetexchange.example.com'
)
ON CONFLICT (id) DO NOTHING;