-- Common queries for development, reports, and testing.

-- Current active students with class and term
SELECT * FROM v_current_enrollments
ORDER BY class_name, section, student_name;

-- All teaching assignments
SELECT * FROM v_teaching_assignment_details
ORDER BY academic_year_name, term_name, class_name, section, subject_name;

-- Detailed attendance
SELECT * FROM v_attendance_details
ORDER BY session_date DESC, class_name, student_name;

-- Student attendance percentages
SELECT * FROM v_student_attendance_summary
ORDER BY present_percentage ASC, student_name;

-- Daily class summary
SELECT * FROM v_daily_class_attendance_summary
ORDER BY session_date DESC, class_name, subject_name;

-- Students with three or more absences
SELECT
    student_id,
    admission_number,
    student_name,
    absent_count,
    present_percentage
FROM v_student_attendance_summary
WHERE absent_count >= 3
ORDER BY absent_count DESC, student_name;

-- Recent corrections and other changes
SELECT
    id, table_name, entity_id, action, performed_by,
    performed_at, reason, old_values, new_values
FROM audit_logs
ORDER BY performed_at DESC
LIMIT 100;

-- Example: authorized correction (replace IDs and text)
-- SELECT * FROM correct_attendance_record(
--     p_record_id      => 1,
--     p_new_status     => 'EXCUSED',
--     p_remarks        => 'Medical documentation received',
--     p_performed_by   => 1,
--     p_reason         => 'Attendance corrected after document verification'
-- );
