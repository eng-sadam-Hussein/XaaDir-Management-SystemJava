-- Read-only database validation and health report.

-- 1) PostgreSQL and active database
SELECT current_database() AS database_name,
       current_user AS database_user,
       version() AS postgresql_version;

-- 2) Expected 14 core tables
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
  AND table_type = 'BASE TABLE'
ORDER BY table_name;

SELECT COUNT(*) AS core_table_count
FROM information_schema.tables
WHERE table_schema = 'public'
  AND table_type = 'BASE TABLE'
  AND table_name IN (
      'roles', 'users', 'user_roles', 'teachers', 'students',
      'academic_years', 'terms', 'classes', 'subjects', 'enrollments',
      'teaching_assignments', 'attendance_sessions', 'attendance_records',
      'audit_logs'
  );

-- Expected: 14

-- 3) Views
SELECT table_name AS view_name
FROM information_schema.views
WHERE table_schema = 'public'
ORDER BY table_name;

-- 4) Foreign keys
SELECT
    tc.table_name,
    tc.constraint_name,
    kcu.column_name,
    ccu.table_name AS referenced_table,
    ccu.column_name AS referenced_column
FROM information_schema.table_constraints tc
JOIN information_schema.key_column_usage kcu
  ON tc.constraint_name = kcu.constraint_name
 AND tc.table_schema = kcu.table_schema
JOIN information_schema.constraint_column_usage ccu
  ON ccu.constraint_name = tc.constraint_name
 AND ccu.table_schema = tc.table_schema
WHERE tc.constraint_type = 'FOREIGN KEY'
  AND tc.table_schema = 'public'
ORDER BY tc.table_name, tc.constraint_name;

-- 5) Enabled triggers
SELECT event_object_table AS table_name,
       trigger_name,
       action_timing,
       event_manipulation
FROM information_schema.triggers
WHERE trigger_schema = 'public'
ORDER BY event_object_table, trigger_name, event_manipulation;

-- 6) Important functions
SELECT routine_name
FROM information_schema.routines
WHERE routine_schema = 'public'
  AND routine_type = 'FUNCTION'
ORDER BY routine_name;

-- 7) Data integrity checks: every result should be zero rows or zero count.
SELECT e.*
FROM enrollments e
LEFT JOIN students s ON s.id = e.student_id
LEFT JOIN classes c ON c.id = e.class_id
LEFT JOIN terms t ON t.id = e.term_id
WHERE s.id IS NULL OR c.id IS NULL OR t.id IS NULL;

SELECT ar.*
FROM attendance_records ar
LEFT JOIN attendance_sessions ses ON ses.id = ar.attendance_session_id
LEFT JOIN students st ON st.id = ar.student_id
WHERE ses.id IS NULL OR st.id IS NULL;

SELECT attendance_session_id, student_id, COUNT(*) AS duplicate_count
FROM attendance_records
GROUP BY attendance_session_id, student_id
HAVING COUNT(*) > 1;

SELECT is_current, COUNT(*)
FROM academic_years
WHERE is_current
GROUP BY is_current
HAVING COUNT(*) > 1;

-- 8) Useful live totals
SELECT 'users' AS entity, COUNT(*) AS total FROM users
UNION ALL SELECT 'teachers', COUNT(*) FROM teachers
UNION ALL SELECT 'students', COUNT(*) FROM students
UNION ALL SELECT 'classes', COUNT(*) FROM classes
UNION ALL SELECT 'subjects', COUNT(*) FROM subjects
UNION ALL SELECT 'enrollments', COUNT(*) FROM enrollments
UNION ALL SELECT 'teaching_assignments', COUNT(*) FROM teaching_assignments
UNION ALL SELECT 'attendance_sessions', COUNT(*) FROM attendance_sessions
UNION ALL SELECT 'attendance_records', COUNT(*) FROM attendance_records
UNION ALL SELECT 'audit_logs', COUNT(*) FROM audit_logs;
