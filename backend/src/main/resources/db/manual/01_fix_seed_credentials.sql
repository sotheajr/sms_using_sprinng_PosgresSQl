-- =========================================================================
-- Immediate seed-login fix — run directly in the Supabase SQL Editor.
-- No redeploy / migration reset required.
--   developer / Developer@123
--   director  / Director@123
-- Both hashes below are valid BCrypt ($2a$10$) and verified against the
-- passwords above.
-- =========================================================================

UPDATE sys_user
SET password_hash         = '$2a$10$A6NQ6sc5i0PARj1HekjjqOKJeDSOn2VsbpnvgiiFxqI7tZ8BVdAiW',
    is_active             = 1,
    is_locked             = 0,
    failed_login_attempts = 0,
    locked_at             = NULL,
    is_deleted            = 0,
    updated_at            = CURRENT_TIMESTAMP,
    updated_by            = 'SYSTEM'
WHERE username = 'developer';

UPDATE sys_user
SET password_hash         = '$2a$10$kGjLgs2/0L4BcBchF.A1su18uaT6/ib6XR59iSTLjfeBR5gaJ6/A2',
    is_active             = 1,
    is_locked             = 0,
    failed_login_attempts = 0,
    locked_at             = NULL,
    is_deleted            = 0,
    updated_at            = CURRENT_TIMESTAMP,
    updated_by            = 'SYSTEM'
WHERE username = 'director';