# XaaDir Database Business Rules

## Identity and security

- Username and email are unique without regard to letter case.
- Passwords are stored only as hashes.
- User status is `ACTIVE`, `INACTIVE`, or `SUSPENDED`.
- A teacher profile can only be created for an active user who already has the `TEACHER` role.
- Role assignment is many-to-many through `user_roles`.

## Academic calendar

- An academic year must have a start date earlier than its end date.
- Only one academic year can be marked `is_current = true`.
- A current academic year must be `ACTIVE`.
- Terms must fit fully inside their academic year.
- Terms in the same academic year cannot overlap.
- Only one term per academic year can be `ACTIVE`.

## Students and enrollment

- Admission numbers are unique without regard to case.
- A new enrollment requires an active student, active class, and non-closed term.
- Enrollment dates must be inside the term.
- A student cannot have overlapping enrollments in the same term.
- Transfer history is preserved using `end_date` and status instead of deleting records.

## Teaching assignments

- A teaching assignment requires an active teacher, user account, class, and subject.
- Assignment dates must fit inside the term.
- A class + subject cannot have overlapping teacher assignments in the same term.
- Historical assignments remain available for reports.

## Attendance

- Attendance is modeled as a session and its student records.
- A session belongs to one teaching assignment.
- A session date must fall inside the assignment effective period.
- Session creator must be the assigned teacher or an admin/academic officer.
- Duplicate sessions for the same assignment, date, and start time are prevented.
- A student can have only one record in a session.
- The student must have been enrolled in that class on the session date.
- New records can only be added while a session is `DRAFT`.
- A session cannot be submitted until every eligible student has exactly one record.
- Submitted or locked records cannot be edited directly.
- Admin or academic officer corrections must use `correct_attendance_record(...)` and include a reason.

## Audit and history

- Critical inserts, updates, and deletes are stored in `audit_logs` as JSONB snapshots.
- Audit logs store the table, entity ID, action, actor, time, reason, and client address.
- Application transactions should set `app.current_user_id` and `app.audit_reason`.
- Historical attendance, assignment, and enrollment data should not be hard-deleted by normal application workflows.
