-- Required reference data. Safe to run more than once.

INSERT INTO roles (name, description)
VALUES
    ('ADMIN', 'Full system administration access'),
    ('ACADEMIC_OFFICER', 'Academic operations, enrollment, attendance oversight, and reports'),
    ('TEACHER', 'Assigned class and subject attendance operations'),
    ('STUDENT', 'Reserved for a future student self-service portal')
ON CONFLICT ((lower(name))) DO UPDATE
SET description = EXCLUDED.description;
