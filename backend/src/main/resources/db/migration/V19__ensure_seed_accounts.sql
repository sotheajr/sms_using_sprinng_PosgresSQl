-- ==============================================================================
-- V19: Ensure built-in seed accounts (developer / director) can always log in.
--
-- Idempotent and safe to run on a fresh OR an existing database (e.g. Supabase
-- at v18). It corrects stale/mismatched password hashes, reactivates/unlocks the
-- accounts, clears failed-login counters, and guarantees the role links exist.
--
-- Displayed credentials (frontend quick-login buttons):
--   developer / Developer@123
--   director  / Director@123
-- ==============================================================================

-- ១. តារាង SYS_USER — upsert developer (Password: Developer@123)
INSERT INTO SYS_USER (
    username, password_hash, full_name_kh, full_name_en, email, phone_number,
    branch_id, is_active, is_locked, failed_login_attempts, created_by, updated_by
) VALUES (
    'developer',
    '$2a$10$A6NQ6sc5i0PARj1HekjjqOKJeDSOn2VsbpnvgiiFxqI7tZ8BVdAiW',
    N'អ្នកគ្រប់គ្រងបច្ចេកទេស', 'System Developer', 'developer@school.com', '012345678',
    1, 1, 0, 0, 'SYSTEM', 'SYSTEM'
)
ON CONFLICT (username) DO UPDATE SET
    password_hash        = EXCLUDED.password_hash,
    is_active            = 1,
    is_locked            = 0,
    failed_login_attempts = 0,
    locked_at            = NULL,
    is_deleted           = 0,
    updated_at           = CURRENT_TIMESTAMP,
    updated_by           = 'SYSTEM';

-- ២. តារាង SYS_USER — upsert director (Password: Director@123)
INSERT INTO SYS_USER (
    username, password_hash, full_name_kh, full_name_en, email, phone_number,
    branch_id, is_active, is_locked, failed_login_attempts, created_by, updated_by
) VALUES (
    'director',
    '$2a$10$kGjLgs2/0L4BcBchF.A1su18uaT6/ib6XR59iSTLjfeBR5gaJ6/A2',
    N'លោកនាយកសាលា', 'School Director', 'director@school.com', '012987654',
    1, 1, 0, 0, 'SYSTEM', 'SYSTEM'
)
ON CONFLICT (username) DO UPDATE SET
    password_hash        = EXCLUDED.password_hash,
    is_active            = 1,
    is_locked            = 0,
    failed_login_attempts = 0,
    locked_at            = NULL,
    is_deleted           = 0,
    updated_at           = CURRENT_TIMESTAMP,
    updated_by           = 'SYSTEM';

-- ៣. ភ្ជាប់តួនាទី (idempotent)
INSERT INTO USER_ROLE (user_id, role_id, created_by, updated_by)
SELECT u.id, r.id, 'SYSTEM', 'SYSTEM'
FROM SYS_USER u, ROLE r
WHERE u.username = 'developer' AND r.code = 'DEVELOPER'
ON CONFLICT (user_id, role_id) DO NOTHING;

INSERT INTO USER_ROLE (user_id, role_id, created_by, updated_by)
SELECT u.id, r.id, 'SYSTEM', 'SYSTEM'
FROM SYS_USER u, ROLE r
WHERE u.username = 'director' AND r.code = 'SCHOOL_DIRECTOR'
ON CONFLICT (user_id, role_id) DO NOTHING;