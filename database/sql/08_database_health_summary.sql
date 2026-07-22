SELECT current_database() AS database_name,
       current_user AS database_user,
       version() AS postgresql_version;

SELECT
    (SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='public' AND table_type='BASE TABLE') AS all_public_tables,
    (SELECT COUNT(*) FROM information_schema.views WHERE table_schema='public') AS all_public_views,
    (SELECT COUNT(DISTINCT routine_name) FROM information_schema.routines WHERE routine_schema='public' AND routine_type='FUNCTION') AS all_public_functions,
    (SELECT COUNT(*) FROM roles) AS roles,
    (SELECT COUNT(*) FROM students) AS students,
    (SELECT COUNT(*) FROM attendance_sessions) AS attendance_sessions,
    (SELECT COUNT(*) FROM attendance_records) AS attendance_records;
