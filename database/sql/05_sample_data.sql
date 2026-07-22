-- ============================================================================
-- OPTIONAL LOCAL DEVELOPMENT SAMPLE DATA
-- Do not use demo credentials in production.
-- Requires 02_schema.sql, 03_indexes_views_functions.sql, and 04_seed_reference_data.sql.
-- ============================================================================

BEGIN;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Demo-only passwords:
-- admin / ChangeMe@2026!
-- teacher1 / ChangeMe@2026!
-- Change these immediately if you use this data.

INSERT INTO users (full_name, username, email, password_hash, phone, status)
VALUES
    ('System Administrator', 'admin', 'admin@xaadir.local', crypt('ChangeMe@2026!', gen_salt('bf', 12)), '+252610000001', 'ACTIVE'),
    ('Ahmed Ali Hassan', 'teacher1', 'teacher1@xaadir.local', crypt('ChangeMe@2026!', gen_salt('bf', 12)), '+252610000002', 'ACTIVE')
ON CONFLICT ((lower(username))) DO NOTHING;

INSERT INTO user_roles (user_id, role_id, assigned_by)
SELECT u.id, r.id, a.id
FROM users u
JOIN roles r ON r.name = CASE WHEN u.username = 'admin' THEN 'ADMIN' ELSE 'TEACHER' END
CROSS JOIN users a
WHERE u.username IN ('admin', 'teacher1')
  AND a.username = 'admin'
ON CONFLICT DO NOTHING;

INSERT INTO teachers (user_id, employee_number, specialization, hire_date, status)
SELECT id, 'TCH-0001', 'Mathematics', DATE '2025-01-10', 'ACTIVE'
FROM users
WHERE username = 'teacher1'
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO academic_years (name, start_date, end_date, status, is_current)
VALUES ('2026 Academic Year', DATE '2026-01-01', DATE '2026-12-31', 'ACTIVE', TRUE)
ON CONFLICT ((lower(name))) DO NOTHING;

INSERT INTO terms (academic_year_id, name, start_date, end_date, status)
SELECT ay.id, 'Semester 2', DATE '2026-07-01', DATE '2026-12-15', 'ACTIVE'
FROM academic_years ay
WHERE ay.name = '2026 Academic Year'
ON CONFLICT (academic_year_id, name) DO NOTHING;

INSERT INTO classes (class_name, section, level, room, capacity, status)
VALUES
    ('Form 1', 'A', 'Secondary', 'Room 101', 40, 'ACTIVE'),
    ('Form 2', 'A', 'Secondary', 'Room 201', 40, 'ACTIVE')
ON CONFLICT ((lower(class_name)), (lower(section))) DO NOTHING;

INSERT INTO subjects (subject_code, subject_name, description, status)
VALUES
    ('MAT101', 'Mathematics', 'Core mathematics subject', 'ACTIVE'),
    ('ENG101', 'English', 'English language and communication', 'ACTIVE')
ON CONFLICT ((lower(subject_code))) DO NOTHING;

INSERT INTO students (
    admission_number, full_name, gender, date_of_birth,
    guardian_name, guardian_phone, admission_date, status
)
VALUES
    ('STD-0001', 'Abdirahman Mohamed Ali', 'MALE', DATE '2011-03-11', 'Mohamed Ali', '+252611000001', DATE '2026-01-10', 'ACTIVE'),
    ('STD-0002', 'Amina Ahmed Nur', 'FEMALE', DATE '2011-07-22', 'Ahmed Nur', '+252611000002', DATE '2026-01-10', 'ACTIVE'),
    ('STD-0003', 'Yusuf Hassan Omar', 'MALE', DATE '2010-11-04', 'Hassan Omar', '+252611000003', DATE '2026-01-10', 'ACTIVE'),
    ('STD-0004', 'Hodan Abdullahi Warsame', 'FEMALE', DATE '2011-02-17', 'Abdullahi Warsame', '+252611000004', DATE '2026-01-10', 'ACTIVE'),
    ('STD-0005', 'Ibrahim Said Aden', 'MALE', DATE '2011-09-30', 'Said Aden', '+252611000005', DATE '2026-01-10', 'ACTIVE')
ON CONFLICT ((lower(admission_number))) DO NOTHING;

INSERT INTO enrollments (
    student_id, class_id, term_id, enrollment_date, status, created_by
)
SELECT st.id, c.id, tr.id, DATE '2026-07-01', 'ACTIVE', admin_user.id
FROM students st
CROSS JOIN classes c
CROSS JOIN terms tr
CROSS JOIN users admin_user
WHERE st.admission_number IN ('STD-0001', 'STD-0002', 'STD-0003', 'STD-0004', 'STD-0005')
  AND c.class_name = 'Form 1' AND c.section = 'A'
  AND tr.name = 'Semester 2'
  AND admin_user.username = 'admin'
  AND NOT EXISTS (
      SELECT 1 FROM enrollments e
      WHERE e.student_id = st.id AND e.class_id = c.id AND e.term_id = tr.id
  );

INSERT INTO teaching_assignments (
    teacher_id, class_id, subject_id, term_id,
    effective_from, status, created_by
)
SELECT t.id, c.id, s.id, tr.id,
       DATE '2026-07-01', 'ACTIVE', admin_user.id
FROM teachers t
JOIN users teacher_user ON teacher_user.id = t.user_id
CROSS JOIN classes c
CROSS JOIN subjects s
CROSS JOIN terms tr
CROSS JOIN users admin_user
WHERE teacher_user.username = 'teacher1'
  AND c.class_name = 'Form 1' AND c.section = 'A'
  AND s.subject_code = 'MAT101'
  AND tr.name = 'Semester 2'
  AND admin_user.username = 'admin'
  AND NOT EXISTS (
      SELECT 1 FROM teaching_assignments ta
      WHERE ta.teacher_id = t.id
        AND ta.class_id = c.id
        AND ta.subject_id = s.id
        AND ta.term_id = tr.id
        AND ta.effective_from = DATE '2026-07-01'
  );

INSERT INTO attendance_sessions (
    teaching_assignment_id, session_date, start_time, end_time,
    lesson_topic, status, created_by
)
SELECT ta.id, DATE '2026-08-10', TIME '08:00', TIME '08:45',
       'Introduction to Algebra', 'DRAFT', teacher_user.id
FROM teaching_assignments ta
JOIN teachers t ON t.id = ta.teacher_id
JOIN users teacher_user ON teacher_user.id = t.user_id
JOIN subjects s ON s.id = ta.subject_id
JOIN classes c ON c.id = ta.class_id
WHERE teacher_user.username = 'teacher1'
  AND s.subject_code = 'MAT101'
  AND c.class_name = 'Form 1' AND c.section = 'A'
  AND NOT EXISTS (
      SELECT 1 FROM attendance_sessions ses
      WHERE ses.teaching_assignment_id = ta.id
        AND ses.session_date = DATE '2026-08-10'
        AND ses.start_time = TIME '08:00'
        AND ses.status <> 'CANCELLED'
  );

INSERT INTO attendance_records (
    attendance_session_id, student_id, attendance_status, remarks, marked_by
)
SELECT ses.id,
       st.id,
       CASE st.admission_number
           WHEN 'STD-0003' THEN 'ABSENT'
           WHEN 'STD-0005' THEN 'LATE'
           ELSE 'PRESENT'
       END,
       CASE st.admission_number
           WHEN 'STD-0003' THEN 'Absent without prior notice'
           WHEN 'STD-0005' THEN 'Arrived 10 minutes late'
           ELSE NULL
       END,
       teacher_user.id
FROM attendance_sessions ses
JOIN teaching_assignments ta ON ta.id = ses.teaching_assignment_id
JOIN teachers t ON t.id = ta.teacher_id
JOIN users teacher_user ON teacher_user.id = t.user_id
JOIN enrollments e ON e.class_id = ta.class_id AND e.term_id = ta.term_id
JOIN students st ON st.id = e.student_id
WHERE ses.session_date = DATE '2026-08-10'
  AND ses.start_time = TIME '08:00'
  AND ses.status = 'DRAFT'
  AND teacher_user.username = 'teacher1'
  AND NOT EXISTS (
      SELECT 1 FROM attendance_records ar
      WHERE ar.attendance_session_id = ses.id AND ar.student_id = st.id
  );

-- Submit the demo session only when it is still DRAFT.
DO $$
DECLARE
    v_session_id BIGINT;
    v_teacher_user_id BIGINT;
BEGIN
    SELECT ses.id, t.user_id
      INTO v_session_id, v_teacher_user_id
      FROM attendance_sessions ses
      JOIN teaching_assignments ta ON ta.id = ses.teaching_assignment_id
      JOIN teachers t ON t.id = ta.teacher_id
     WHERE ses.session_date = DATE '2026-08-10'
       AND ses.start_time = TIME '08:00'
       AND ses.status = 'DRAFT'
     LIMIT 1;

    IF v_session_id IS NOT NULL THEN
        PERFORM submit_attendance_session(v_session_id, v_teacher_user_id);
    END IF;
END;
$$;

COMMIT;
