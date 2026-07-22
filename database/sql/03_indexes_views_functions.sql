-- ============================================================================
-- XaaDir indexes, validation triggers, operational functions, audit, and views
-- Run after 02_schema.sql
-- ============================================================================

BEGIN;
SET LOCAL client_min_messages = WARNING;
SET LOCAL TIME ZONE 'UTC';

-- --------------------------------------------------------------------------
-- Case-insensitive uniqueness and performance indexes
-- --------------------------------------------------------------------------
CREATE UNIQUE INDEX uq_roles_name_ci ON roles (lower(name));
CREATE UNIQUE INDEX uq_users_username_ci ON users (lower(username));
CREATE UNIQUE INDEX uq_users_email_ci ON users (lower(email));
CREATE UNIQUE INDEX uq_teachers_employee_number_ci ON teachers (lower(employee_number));
CREATE UNIQUE INDEX uq_students_admission_number_ci ON students (lower(admission_number));
CREATE UNIQUE INDEX uq_students_email_ci ON students (lower(email)) WHERE email IS NOT NULL;
CREATE UNIQUE INDEX uq_academic_years_name_ci ON academic_years (lower(name));
CREATE UNIQUE INDEX uq_academic_years_one_current ON academic_years (is_current) WHERE is_current;
CREATE UNIQUE INDEX uq_terms_one_active_per_year ON terms (academic_year_id) WHERE status = 'ACTIVE';
CREATE UNIQUE INDEX uq_classes_name_section_ci ON classes (lower(class_name), lower(section));
CREATE UNIQUE INDEX uq_subjects_code_ci ON subjects (lower(subject_code));

CREATE INDEX idx_user_roles_role ON user_roles (role_id);
CREATE INDEX idx_teachers_status ON teachers (status);
CREATE INDEX idx_students_status ON students (status);
CREATE INDEX idx_students_full_name ON students (lower(full_name));
CREATE INDEX idx_terms_year_dates ON terms (academic_year_id, start_date, end_date);
CREATE INDEX idx_enrollments_student_term ON enrollments (student_id, term_id);
CREATE INDEX idx_enrollments_class_term ON enrollments (class_id, term_id);
CREATE INDEX idx_assignments_teacher_term ON teaching_assignments (teacher_id, term_id);
CREATE INDEX idx_assignments_class_subject_term ON teaching_assignments (class_id, subject_id, term_id);
CREATE INDEX idx_sessions_date ON attendance_sessions (session_date);
CREATE INDEX idx_sessions_assignment_date ON attendance_sessions (teaching_assignment_id, session_date);
CREATE UNIQUE INDEX uq_sessions_active_slot
    ON attendance_sessions (teaching_assignment_id, session_date, start_time)
    WHERE status <> 'CANCELLED';
CREATE INDEX idx_records_student ON attendance_records (student_id);
CREATE INDEX idx_records_session ON attendance_records (attendance_session_id);
CREATE INDEX idx_records_status ON attendance_records (attendance_status);
CREATE INDEX idx_audit_table_entity ON audit_logs (table_name, entity_id);
CREATE INDEX idx_audit_performed_at ON audit_logs (performed_at DESC);
CREATE INDEX idx_audit_performed_by ON audit_logs (performed_by);

-- --------------------------------------------------------------------------
-- Generic updated_at trigger
-- --------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_users_updated_at BEFORE UPDATE ON users
FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_teachers_updated_at BEFORE UPDATE ON teachers
FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_students_updated_at BEFORE UPDATE ON students
FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_academic_years_updated_at BEFORE UPDATE ON academic_years
FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_terms_updated_at BEFORE UPDATE ON terms
FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_classes_updated_at BEFORE UPDATE ON classes
FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_subjects_updated_at BEFORE UPDATE ON subjects
FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_enrollments_updated_at BEFORE UPDATE ON enrollments
FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_assignments_updated_at BEFORE UPDATE ON teaching_assignments
FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_sessions_updated_at BEFORE UPDATE ON attendance_sessions
FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER trg_records_updated_at BEFORE UPDATE ON attendance_records
FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- --------------------------------------------------------------------------
-- Teacher account must be active and have TEACHER role
-- --------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION validate_teacher_user()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM users u
        WHERE u.id = NEW.user_id
          AND u.status = 'ACTIVE'
    ) THEN
        RAISE EXCEPTION 'Teacher user % must exist and be ACTIVE', NEW.user_id;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM user_roles ur
        JOIN roles r ON r.id = ur.role_id
        WHERE ur.user_id = NEW.user_id
          AND r.name = 'TEACHER'
    ) THEN
        RAISE EXCEPTION 'User % must have the TEACHER role before teacher profile creation', NEW.user_id;
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_validate_teacher_user
BEFORE INSERT OR UPDATE OF user_id ON teachers
FOR EACH ROW EXECUTE FUNCTION validate_teacher_user();

-- --------------------------------------------------------------------------
-- Term must fit its academic year and must not overlap another term
-- --------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION validate_term_dates()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_year_start DATE;
    v_year_end   DATE;
BEGIN
    SELECT start_date, end_date
      INTO v_year_start, v_year_end
      FROM academic_years
     WHERE id = NEW.academic_year_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Academic year % does not exist', NEW.academic_year_id;
    END IF;

    IF NEW.start_date < v_year_start OR NEW.end_date > v_year_end THEN
        RAISE EXCEPTION 'Term dates must be inside academic year dates (% to %)', v_year_start, v_year_end;
    END IF;

    IF EXISTS (
        SELECT 1
          FROM terms t
         WHERE t.academic_year_id = NEW.academic_year_id
           AND t.id <> COALESCE(NEW.id, -1)
           AND daterange(t.start_date, t.end_date, '[]')
               && daterange(NEW.start_date, NEW.end_date, '[]')
    ) THEN
        RAISE EXCEPTION 'Term date range overlaps another term in the same academic year';
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_validate_term_dates
BEFORE INSERT OR UPDATE OF academic_year_id, start_date, end_date ON terms
FOR EACH ROW EXECUTE FUNCTION validate_term_dates();

-- --------------------------------------------------------------------------
-- Enrollment validation and prevention of overlapping class enrollments
-- --------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION validate_enrollment()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_term_start DATE;
    v_term_end   DATE;
BEGIN
    SELECT start_date, end_date
      INTO v_term_start, v_term_end
      FROM terms
     WHERE id = NEW.term_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Term % does not exist', NEW.term_id;
    END IF;

    -- New enrollments and structural changes require active master data.
    -- Status-only updates remain possible later for historical closing/transfer work.
    IF TG_OP = 'INSERT'
       OR NEW.student_id IS DISTINCT FROM OLD.student_id
       OR NEW.class_id IS DISTINCT FROM OLD.class_id
       OR NEW.term_id IS DISTINCT FROM OLD.term_id
       OR NEW.enrollment_date IS DISTINCT FROM OLD.enrollment_date
       OR NEW.end_date IS DISTINCT FROM OLD.end_date THEN

        IF EXISTS (SELECT 1 FROM terms WHERE id = NEW.term_id AND status = 'CLOSED') THEN
            RAISE EXCEPTION 'Term % is CLOSED', NEW.term_id;
        END IF;

        IF NOT EXISTS (SELECT 1 FROM students WHERE id = NEW.student_id AND status = 'ACTIVE') THEN
            RAISE EXCEPTION 'Student % must be ACTIVE for enrollment creation or structural changes', NEW.student_id;
        END IF;

        IF NOT EXISTS (SELECT 1 FROM classes WHERE id = NEW.class_id AND status = 'ACTIVE') THEN
            RAISE EXCEPTION 'Class % must be ACTIVE for enrollment creation or structural changes', NEW.class_id;
        END IF;
    END IF;

    IF NEW.enrollment_date < v_term_start OR NEW.enrollment_date > v_term_end THEN
        RAISE EXCEPTION 'Enrollment date must be inside the term (% to %)', v_term_start, v_term_end;
    END IF;

    IF NEW.end_date IS NOT NULL AND NEW.end_date > v_term_end THEN
        RAISE EXCEPTION 'Enrollment end date must not exceed term end date %', v_term_end;
    END IF;

    IF NEW.status <> 'CANCELLED' AND EXISTS (
        SELECT 1
          FROM enrollments e
         WHERE e.student_id = NEW.student_id
           AND e.term_id = NEW.term_id
           AND e.id <> COALESCE(NEW.id, -1)
           AND e.status <> 'CANCELLED'
           AND daterange(e.enrollment_date, COALESCE(e.end_date, v_term_end), '[]')
               && daterange(NEW.enrollment_date, COALESCE(NEW.end_date, v_term_end), '[]')
    ) THEN
        RAISE EXCEPTION 'Student % already has an overlapping enrollment in this term', NEW.student_id;
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_validate_enrollment
BEFORE INSERT OR UPDATE OF student_id, class_id, term_id, enrollment_date, end_date, status
ON enrollments
FOR EACH ROW EXECUTE FUNCTION validate_enrollment();

-- --------------------------------------------------------------------------
-- Teaching assignment validation and overlap prevention
-- --------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION validate_teaching_assignment()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_term_start DATE;
    v_term_end   DATE;
BEGIN
    SELECT start_date, end_date
      INTO v_term_start, v_term_end
      FROM terms
     WHERE id = NEW.term_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Term % does not exist', NEW.term_id;
    END IF;

    -- New assignments and structural/date changes require active master data.
    -- Status-only changes may still close historical assignments later.
    IF TG_OP = 'INSERT'
       OR NEW.teacher_id IS DISTINCT FROM OLD.teacher_id
       OR NEW.class_id IS DISTINCT FROM OLD.class_id
       OR NEW.subject_id IS DISTINCT FROM OLD.subject_id
       OR NEW.term_id IS DISTINCT FROM OLD.term_id
       OR NEW.effective_from IS DISTINCT FROM OLD.effective_from
       OR NEW.effective_to IS DISTINCT FROM OLD.effective_to THEN

        IF EXISTS (SELECT 1 FROM terms WHERE id = NEW.term_id AND status = 'CLOSED') THEN
            RAISE EXCEPTION 'Term % is CLOSED', NEW.term_id;
        END IF;

        IF NOT EXISTS (
            SELECT 1
              FROM teachers t
              JOIN users u ON u.id = t.user_id
             WHERE t.id = NEW.teacher_id
               AND t.status = 'ACTIVE'
               AND u.status = 'ACTIVE'
        ) THEN
            RAISE EXCEPTION 'Teacher % and linked user account must both be ACTIVE', NEW.teacher_id;
        END IF;

        IF NOT EXISTS (SELECT 1 FROM classes WHERE id = NEW.class_id AND status = 'ACTIVE') THEN
            RAISE EXCEPTION 'Class % must be ACTIVE', NEW.class_id;
        END IF;

        IF NOT EXISTS (SELECT 1 FROM subjects WHERE id = NEW.subject_id AND status = 'ACTIVE') THEN
            RAISE EXCEPTION 'Subject % must be ACTIVE', NEW.subject_id;
        END IF;
    END IF;

    IF NEW.effective_from < v_term_start OR NEW.effective_from > v_term_end THEN
        RAISE EXCEPTION 'Assignment start date must be inside term dates (% to %)', v_term_start, v_term_end;
    END IF;

    IF NEW.effective_to IS NOT NULL AND NEW.effective_to > v_term_end THEN
        RAISE EXCEPTION 'Assignment end date must not exceed term end date %', v_term_end;
    END IF;

    IF NEW.status <> 'INACTIVE' AND EXISTS (
        SELECT 1
          FROM teaching_assignments ta
         WHERE ta.class_id = NEW.class_id
           AND ta.subject_id = NEW.subject_id
           AND ta.term_id = NEW.term_id
           AND ta.id <> COALESCE(NEW.id, -1)
           AND ta.status <> 'INACTIVE'
           AND daterange(ta.effective_from, COALESCE(ta.effective_to, v_term_end), '[]')
               && daterange(NEW.effective_from, COALESCE(NEW.effective_to, v_term_end), '[]')
    ) THEN
        RAISE EXCEPTION 'This class and subject already have an overlapping teacher assignment';
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_validate_teaching_assignment
BEFORE INSERT OR UPDATE OF teacher_id, class_id, subject_id, term_id,
    effective_from, effective_to, status
ON teaching_assignments
FOR EACH ROW EXECUTE FUNCTION validate_teaching_assignment();

-- --------------------------------------------------------------------------
-- Attendance session must match an active assignment and its effective dates
-- --------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION validate_attendance_session()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_from       DATE;
    v_to         DATE;
    v_term_end   DATE;
    v_status     VARCHAR(20);
    v_teacher_user_id BIGINT;
BEGIN
    SELECT ta.effective_from,
           ta.effective_to,
           tr.end_date,
           ta.status,
           t.user_id
      INTO v_from, v_to, v_term_end, v_status, v_teacher_user_id
      FROM teaching_assignments ta
      JOIN terms tr ON tr.id = ta.term_id
      JOIN teachers t ON t.id = ta.teacher_id
     WHERE ta.id = NEW.teaching_assignment_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Teaching assignment % does not exist', NEW.teaching_assignment_id;
    END IF;

    IF TG_OP = 'INSERT' AND v_status <> 'ACTIVE' THEN
        RAISE EXCEPTION 'New attendance sessions require an ACTIVE teaching assignment';
    END IF;

    IF NEW.session_date < v_from
       OR NEW.session_date > COALESCE(v_to, v_term_end) THEN
        RAISE EXCEPTION 'Session date is outside the teaching assignment effective dates';
    END IF;

    IF NEW.created_by <> v_teacher_user_id AND NOT EXISTS (
        SELECT 1
          FROM user_roles ur
          JOIN roles r ON r.id = ur.role_id
         WHERE ur.user_id = NEW.created_by
           AND r.name IN ('ADMIN', 'ACADEMIC_OFFICER')
    ) THEN
        RAISE EXCEPTION 'Session creator must be the assigned teacher or an authorized officer';
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_validate_attendance_session
BEFORE INSERT OR UPDATE OF teaching_assignment_id, session_date, created_by
ON attendance_sessions
FOR EACH ROW EXECUTE FUNCTION validate_attendance_session();

-- --------------------------------------------------------------------------
-- Attendance record student eligibility and locked-session protection
-- --------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION validate_attendance_record()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_session_id BIGINT;
    v_student_id BIGINT;
    v_session_status VARCHAR(20);
    v_session_date DATE;
    v_class_id BIGINT;
    v_term_id BIGINT;
    v_allow_correction BOOLEAN;
BEGIN
    IF TG_OP = 'DELETE' THEN
        v_session_id := OLD.attendance_session_id;
        v_student_id := OLD.student_id;
    ELSE
        v_session_id := NEW.attendance_session_id;
        v_student_id := NEW.student_id;
    END IF;

    SELECT s.status, s.session_date, ta.class_id, ta.term_id
      INTO v_session_status, v_session_date, v_class_id, v_term_id
      FROM attendance_sessions s
      JOIN teaching_assignments ta ON ta.id = s.teaching_assignment_id
     WHERE s.id = v_session_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Attendance session % does not exist', v_session_id;
    END IF;

    v_allow_correction := COALESCE(
        NULLIF(current_setting('app.allow_attendance_correction', true), '')::BOOLEAN,
        FALSE
    );

    IF v_session_status = 'CANCELLED' THEN
        RAISE EXCEPTION 'Attendance records cannot be changed for a CANCELLED session';
    END IF;

    IF v_session_status IN ('SUBMITTED', 'LOCKED') AND NOT v_allow_correction THEN
        RAISE EXCEPTION 'Attendance session % is %. Use the authorized correction function',
            v_session_id, v_session_status;
    END IF;

    IF TG_OP = 'INSERT' AND v_session_status <> 'DRAFT' THEN
        RAISE EXCEPTION 'New attendance records can only be added to a DRAFT session';
    END IF;

    IF TG_OP <> 'DELETE' AND NOT EXISTS (
        SELECT 1
          FROM enrollments e
         WHERE e.student_id = v_student_id
           AND e.class_id = v_class_id
           AND e.term_id = v_term_id
           AND e.status <> 'CANCELLED'
           AND e.enrollment_date <= v_session_date
           AND (e.end_date IS NULL OR e.end_date >= v_session_date)
    ) THEN
        RAISE EXCEPTION 'Student % was not eligible in the class on session date %',
            v_student_id, v_session_date;
    END IF;

    RETURN CASE WHEN TG_OP = 'DELETE' THEN OLD ELSE NEW END;
END;
$$;

CREATE TRIGGER trg_validate_attendance_record
BEFORE INSERT OR UPDATE OR DELETE ON attendance_records
FOR EACH ROW EXECUTE FUNCTION validate_attendance_record();

-- --------------------------------------------------------------------------
-- Session submission requires exactly one record per eligible student
-- --------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION validate_session_submission()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_class_id BIGINT;
    v_term_id BIGINT;
    v_eligible_count BIGINT;
    v_record_count BIGINT;
BEGIN
    IF NEW.status IN ('SUBMITTED', 'LOCKED')
       AND OLD.status IS DISTINCT FROM NEW.status THEN

        SELECT ta.class_id, ta.term_id
          INTO v_class_id, v_term_id
          FROM teaching_assignments ta
         WHERE ta.id = NEW.teaching_assignment_id;

        SELECT COUNT(*)
          INTO v_eligible_count
          FROM enrollments e
         WHERE e.class_id = v_class_id
           AND e.term_id = v_term_id
           AND e.status <> 'CANCELLED'
           AND e.enrollment_date <= NEW.session_date
           AND (e.end_date IS NULL OR e.end_date >= NEW.session_date);

        SELECT COUNT(*)
          INTO v_record_count
          FROM attendance_records ar
         WHERE ar.attendance_session_id = NEW.id;

        IF v_eligible_count = 0 THEN
            RAISE EXCEPTION 'Cannot submit session: no eligible students were enrolled';
        END IF;

        IF v_record_count <> v_eligible_count THEN
            RAISE EXCEPTION 'Cannot submit session: expected % attendance records but found %',
                v_eligible_count, v_record_count;
        END IF;
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_validate_session_submission
BEFORE UPDATE OF status ON attendance_sessions
FOR EACH ROW EXECUTE FUNCTION validate_session_submission();

-- --------------------------------------------------------------------------
-- Generic JSONB audit log
-- Application may set app.current_user_id and app.audit_reason per transaction.
-- --------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION audit_table_changes()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_user_id BIGINT;
    v_reason VARCHAR(500);
    v_entity_id BIGINT;
BEGIN
    BEGIN
        v_user_id := NULLIF(current_setting('app.current_user_id', true), '')::BIGINT;
    EXCEPTION WHEN invalid_text_representation THEN
        v_user_id := NULL;
    END;

    v_reason := NULLIF(current_setting('app.audit_reason', true), '');

    IF TG_OP = 'INSERT' THEN
        v_entity_id := NULLIF(to_jsonb(NEW)->>'id', '')::BIGINT;
        INSERT INTO audit_logs(table_name, entity_id, action, new_values, performed_by, reason)
        VALUES (TG_TABLE_NAME, v_entity_id, 'INSERT', to_jsonb(NEW), v_user_id, v_reason);
        RETURN NEW;
    ELSIF TG_OP = 'UPDATE' THEN
        v_entity_id := NULLIF(to_jsonb(NEW)->>'id', '')::BIGINT;
        INSERT INTO audit_logs(table_name, entity_id, action, old_values, new_values, performed_by, reason)
        VALUES (TG_TABLE_NAME, v_entity_id, 'UPDATE', to_jsonb(OLD), to_jsonb(NEW), v_user_id, v_reason);
        RETURN NEW;
    ELSE
        v_entity_id := NULLIF(to_jsonb(OLD)->>'id', '')::BIGINT;
        INSERT INTO audit_logs(table_name, entity_id, action, old_values, performed_by, reason)
        VALUES (TG_TABLE_NAME, v_entity_id, 'DELETE', to_jsonb(OLD), v_user_id, v_reason);
        RETURN OLD;
    END IF;
END;
$$;

CREATE TRIGGER audit_users AFTER INSERT OR UPDATE OR DELETE ON users
FOR EACH ROW EXECUTE FUNCTION audit_table_changes();
CREATE TRIGGER audit_teachers AFTER INSERT OR UPDATE OR DELETE ON teachers
FOR EACH ROW EXECUTE FUNCTION audit_table_changes();
CREATE TRIGGER audit_students AFTER INSERT OR UPDATE OR DELETE ON students
FOR EACH ROW EXECUTE FUNCTION audit_table_changes();
CREATE TRIGGER audit_academic_years AFTER INSERT OR UPDATE OR DELETE ON academic_years
FOR EACH ROW EXECUTE FUNCTION audit_table_changes();
CREATE TRIGGER audit_terms AFTER INSERT OR UPDATE OR DELETE ON terms
FOR EACH ROW EXECUTE FUNCTION audit_table_changes();
CREATE TRIGGER audit_classes AFTER INSERT OR UPDATE OR DELETE ON classes
FOR EACH ROW EXECUTE FUNCTION audit_table_changes();
CREATE TRIGGER audit_subjects AFTER INSERT OR UPDATE OR DELETE ON subjects
FOR EACH ROW EXECUTE FUNCTION audit_table_changes();
CREATE TRIGGER audit_enrollments AFTER INSERT OR UPDATE OR DELETE ON enrollments
FOR EACH ROW EXECUTE FUNCTION audit_table_changes();
CREATE TRIGGER audit_teaching_assignments AFTER INSERT OR UPDATE OR DELETE ON teaching_assignments
FOR EACH ROW EXECUTE FUNCTION audit_table_changes();
CREATE TRIGGER audit_attendance_sessions AFTER INSERT OR UPDATE OR DELETE ON attendance_sessions
FOR EACH ROW EXECUTE FUNCTION audit_table_changes();
CREATE TRIGGER audit_attendance_records AFTER INSERT OR UPDATE OR DELETE ON attendance_records
FOR EACH ROW EXECUTE FUNCTION audit_table_changes();

-- --------------------------------------------------------------------------
-- Authorized operational functions
-- --------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION submit_attendance_session(
    p_session_id BIGINT,
    p_performed_by BIGINT
)
RETURNS attendance_sessions
LANGUAGE plpgsql
AS $$
DECLARE
    v_session attendance_sessions%ROWTYPE;
    v_teacher_user_id BIGINT;
BEGIN
    SELECT s.*
      INTO v_session
      FROM attendance_sessions s
     WHERE s.id = p_session_id
     FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Attendance session % does not exist', p_session_id;
    END IF;

    SELECT t.user_id
      INTO v_teacher_user_id
      FROM teaching_assignments ta
      JOIN teachers t ON t.id = ta.teacher_id
     WHERE ta.id = v_session.teaching_assignment_id;

    IF v_session.status <> 'DRAFT' THEN
        RAISE EXCEPTION 'Only a DRAFT session can be submitted';
    END IF;

    IF p_performed_by <> v_teacher_user_id AND NOT EXISTS (
        SELECT 1
          FROM user_roles ur
          JOIN roles r ON r.id = ur.role_id
         WHERE ur.user_id = p_performed_by
           AND r.name IN ('ADMIN', 'ACADEMIC_OFFICER')
    ) THEN
        RAISE EXCEPTION 'User % is not authorized to submit this session', p_performed_by;
    END IF;

    PERFORM set_config('app.current_user_id', p_performed_by::TEXT, true);
    PERFORM set_config('app.audit_reason', 'Attendance session submitted', true);

    UPDATE attendance_sessions
       SET status = 'SUBMITTED',
           submitted_at = CURRENT_TIMESTAMP
     WHERE id = p_session_id
     RETURNING * INTO v_session;

    RETURN v_session;
END;
$$;

CREATE OR REPLACE FUNCTION lock_attendance_session(
    p_session_id BIGINT,
    p_performed_by BIGINT
)
RETURNS attendance_sessions
LANGUAGE plpgsql
AS $$
DECLARE
    v_session attendance_sessions%ROWTYPE;
BEGIN
    IF NOT EXISTS (
        SELECT 1
          FROM user_roles ur
          JOIN roles r ON r.id = ur.role_id
         WHERE ur.user_id = p_performed_by
           AND r.name IN ('ADMIN', 'ACADEMIC_OFFICER')
    ) THEN
        RAISE EXCEPTION 'Only ADMIN or ACADEMIC_OFFICER can lock a session';
    END IF;

    SELECT * INTO v_session
      FROM attendance_sessions
     WHERE id = p_session_id
     FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Attendance session % does not exist', p_session_id;
    END IF;

    IF v_session.status <> 'SUBMITTED' THEN
        RAISE EXCEPTION 'Only a SUBMITTED session can be locked';
    END IF;

    PERFORM set_config('app.current_user_id', p_performed_by::TEXT, true);
    PERFORM set_config('app.audit_reason', 'Attendance session locked', true);

    UPDATE attendance_sessions
       SET status = 'LOCKED',
           locked_at = CURRENT_TIMESTAMP
     WHERE id = p_session_id
     RETURNING * INTO v_session;

    RETURN v_session;
END;
$$;

CREATE OR REPLACE FUNCTION correct_attendance_record(
    p_record_id BIGINT,
    p_new_status VARCHAR,
    p_remarks VARCHAR,
    p_performed_by BIGINT,
    p_reason VARCHAR
)
RETURNS attendance_records
LANGUAGE plpgsql
AS $$
DECLARE
    v_record attendance_records%ROWTYPE;
BEGIN
    IF p_new_status NOT IN ('PRESENT', 'ABSENT', 'LATE', 'EXCUSED') THEN
        RAISE EXCEPTION 'Invalid attendance status: %', p_new_status;
    END IF;

    IF p_reason IS NULL OR btrim(p_reason) = '' THEN
        RAISE EXCEPTION 'A correction reason is required';
    END IF;

    IF NOT EXISTS (
        SELECT 1
          FROM users u
          JOIN user_roles ur ON ur.user_id = u.id
          JOIN roles r ON r.id = ur.role_id
         WHERE u.id = p_performed_by
           AND u.status = 'ACTIVE'
           AND r.name IN ('ADMIN', 'ACADEMIC_OFFICER')
    ) THEN
        RAISE EXCEPTION 'Only an active ADMIN or ACADEMIC_OFFICER can correct submitted attendance';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM attendance_records WHERE id = p_record_id) THEN
        RAISE EXCEPTION 'Attendance record % does not exist', p_record_id;
    END IF;

    PERFORM set_config('app.current_user_id', p_performed_by::TEXT, true);
    PERFORM set_config('app.audit_reason', p_reason, true);
    PERFORM set_config('app.allow_attendance_correction', 'true', true);

    UPDATE attendance_records
       SET attendance_status = p_new_status,
           remarks = p_remarks,
           marked_by = p_performed_by,
           marked_at = CURRENT_TIMESTAMP
     WHERE id = p_record_id
     RETURNING * INTO v_record;

    RETURN v_record;
END;
$$;

-- --------------------------------------------------------------------------
-- Reporting views
-- --------------------------------------------------------------------------
CREATE OR REPLACE VIEW v_teaching_assignment_details AS
SELECT
    ta.id AS assignment_id,
    ta.status AS assignment_status,
    ta.effective_from,
    ta.effective_to,
    t.id AS teacher_id,
    u.full_name AS teacher_name,
    t.employee_number,
    c.id AS class_id,
    c.class_name,
    c.section,
    s.id AS subject_id,
    s.subject_code,
    s.subject_name,
    tr.id AS term_id,
    tr.name AS term_name,
    ay.id AS academic_year_id,
    ay.name AS academic_year_name
FROM teaching_assignments ta
JOIN teachers t ON t.id = ta.teacher_id
JOIN users u ON u.id = t.user_id
JOIN classes c ON c.id = ta.class_id
JOIN subjects s ON s.id = ta.subject_id
JOIN terms tr ON tr.id = ta.term_id
JOIN academic_years ay ON ay.id = tr.academic_year_id;

CREATE OR REPLACE VIEW v_attendance_details AS
SELECT
    ar.id AS attendance_record_id,
    ses.id AS attendance_session_id,
    ses.session_date,
    ses.start_time,
    ses.end_time,
    ses.lesson_topic,
    ses.status AS session_status,
    ar.attendance_status,
    ar.remarks,
    ar.marked_at,
    st.id AS student_id,
    st.admission_number,
    st.full_name AS student_name,
    c.id AS class_id,
    c.class_name,
    c.section,
    sub.id AS subject_id,
    sub.subject_code,
    sub.subject_name,
    t.id AS teacher_id,
    u.full_name AS teacher_name,
    tr.id AS term_id,
    tr.name AS term_name,
    ay.id AS academic_year_id,
    ay.name AS academic_year_name
FROM attendance_records ar
JOIN attendance_sessions ses ON ses.id = ar.attendance_session_id
JOIN teaching_assignments ta ON ta.id = ses.teaching_assignment_id
JOIN students st ON st.id = ar.student_id
JOIN classes c ON c.id = ta.class_id
JOIN subjects sub ON sub.id = ta.subject_id
JOIN teachers t ON t.id = ta.teacher_id
JOIN users u ON u.id = t.user_id
JOIN terms tr ON tr.id = ta.term_id
JOIN academic_years ay ON ay.id = tr.academic_year_id;

CREATE OR REPLACE VIEW v_student_attendance_summary AS
SELECT
    student_id,
    admission_number,
    student_name,
    academic_year_id,
    academic_year_name,
    term_id,
    term_name,
    COUNT(*) AS total_sessions,
    COUNT(*) FILTER (WHERE attendance_status = 'PRESENT') AS present_count,
    COUNT(*) FILTER (WHERE attendance_status = 'ABSENT') AS absent_count,
    COUNT(*) FILTER (WHERE attendance_status = 'LATE') AS late_count,
    COUNT(*) FILTER (WHERE attendance_status = 'EXCUSED') AS excused_count,
    ROUND(
        100.0 * COUNT(*) FILTER (WHERE attendance_status = 'PRESENT')
        / NULLIF(COUNT(*), 0),
        2
    ) AS present_percentage
FROM v_attendance_details
WHERE session_status IN ('SUBMITTED', 'LOCKED')
GROUP BY
    student_id, admission_number, student_name,
    academic_year_id, academic_year_name, term_id, term_name;

CREATE OR REPLACE VIEW v_daily_class_attendance_summary AS
SELECT
    session_date,
    class_id,
    class_name,
    section,
    subject_id,
    subject_name,
    COUNT(*) AS total_students,
    COUNT(*) FILTER (WHERE attendance_status = 'PRESENT') AS present_count,
    COUNT(*) FILTER (WHERE attendance_status = 'ABSENT') AS absent_count,
    COUNT(*) FILTER (WHERE attendance_status = 'LATE') AS late_count,
    COUNT(*) FILTER (WHERE attendance_status = 'EXCUSED') AS excused_count,
    ROUND(
        100.0 * COUNT(*) FILTER (WHERE attendance_status = 'PRESENT')
        / NULLIF(COUNT(*), 0),
        2
    ) AS present_percentage
FROM v_attendance_details
WHERE session_status IN ('SUBMITTED', 'LOCKED')
GROUP BY session_date, class_id, class_name, section, subject_id, subject_name;

CREATE OR REPLACE VIEW v_current_enrollments AS
SELECT
    e.id AS enrollment_id,
    e.student_id,
    st.admission_number,
    st.full_name AS student_name,
    e.class_id,
    c.class_name,
    c.section,
    e.term_id,
    tr.name AS term_name,
    ay.name AS academic_year_name,
    e.enrollment_date,
    e.end_date,
    e.status
FROM enrollments e
JOIN students st ON st.id = e.student_id
JOIN classes c ON c.id = e.class_id
JOIN terms tr ON tr.id = e.term_id
JOIN academic_years ay ON ay.id = tr.academic_year_id
WHERE e.status = 'ACTIVE'
  AND CURRENT_DATE BETWEEN e.enrollment_date AND COALESCE(e.end_date, tr.end_date);

COMMIT;
