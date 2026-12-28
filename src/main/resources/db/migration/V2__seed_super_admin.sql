INSERT INTO users (company_id, full_name, username, password, role, is_active, is_deleted, created_at, updated_at)
VALUES (
           NULL,
           'Platform Owner',
           'superadmin',
           '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
           'SUPER_ADMIN',
           TRUE,
           FALSE,
           NOW(),
           NOW()
       )
ON CONFLICT (username) DO NOTHING;