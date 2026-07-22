-- ============================================================================
-- DANGER: DEVELOPMENT ONLY
-- Deletes every table, view, function, trigger, and other object in public.
-- Run only when you intentionally want a completely clean local database.
-- ============================================================================

BEGIN;
DROP SCHEMA IF EXISTS public CASCADE;
CREATE SCHEMA public AUTHORIZATION CURRENT_USER;
GRANT ALL ON SCHEMA public TO CURRENT_USER;
GRANT USAGE ON SCHEMA public TO PUBLIC;
COMMIT;
