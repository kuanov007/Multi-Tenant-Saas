INSERT INTO users (company_id, full_name, username, password, role, is_active, is_deleted)
VALUES (
           NULL,
           'Azamat kuanov',
           'superadmin',
           '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
           'SUPER_ADMIN',
           TRUE,
           FALSE
       )
ON CONFLICT (username) DO NOTHING;