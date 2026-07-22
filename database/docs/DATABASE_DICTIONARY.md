# XaaDir Database Dictionary

## `roles`
Defines system authorization roles.

| Column | Type | Meaning |
|---|---|---|
| id | BIGINT identity | Primary key |
| name | VARCHAR(50) | Unique role name |
| description | VARCHAR(255) | Human-readable purpose |
| created_at | TIMESTAMPTZ | Creation time |

## `users`
Authentication account and shared user profile.

| Column | Type | Meaning |
|---|---|---|
| id | BIGINT identity | Primary key |
| full_name | VARCHAR(150) | Display name |
| username | VARCHAR(80) | Case-insensitive unique login name |
| email | VARCHAR(150) | Case-insensitive unique email |
| password_hash | VARCHAR(255) | BCrypt-compatible encoded password |
| phone | VARCHAR(30) | Optional contact number |
| status | VARCHAR(20) | ACTIVE, INACTIVE, SUSPENDED |
| last_login_at | TIMESTAMPTZ | Most recent successful login |
| created_at / updated_at | TIMESTAMPTZ | Audit timestamps |

## `user_roles`
Many-to-many relation between users and roles.

| Column | Type | Meaning |
|---|---|---|
| user_id | BIGINT FK | User |
| role_id | BIGINT FK | Role |
| assigned_by | BIGINT FK | User who assigned the role |
| assigned_at | TIMESTAMPTZ | Assignment time |

## `teachers`
Teacher employment details linked one-to-one to a user.

| Column | Type | Meaning |
|---|---|---|
| id | BIGINT identity | Primary key |
| user_id | BIGINT FK unique | Login/profile account |
| employee_number | VARCHAR(50) | Case-insensitive unique staff reference |
| specialization | VARCHAR(150) | Primary teaching area |
| hire_date | DATE | Employment date |
| status | VARCHAR(20) | ACTIVE, ON_LEAVE, INACTIVE |

## `students`
Student master profile.

| Column | Type | Meaning |
|---|---|---|
| id | BIGINT identity | Primary key |
| admission_number | VARCHAR(50) | Case-insensitive unique student reference |
| full_name | VARCHAR(150) | Student name |
| gender | VARCHAR(10) | MALE, FEMALE, OTHER |
| date_of_birth | DATE | Optional date of birth |
| email / phone | VARCHAR | Optional student contacts |
| guardian_name / guardian_phone | VARCHAR | Guardian contacts |
| address | VARCHAR(255) | Address |
| admission_date | DATE | Initial admission date |
| status | VARCHAR(20) | ACTIVE, GRADUATED, TRANSFERRED, SUSPENDED, WITHDRAWN |

## `academic_years`
Academic-year boundaries and current-year flag.

| Column | Type | Meaning |
|---|---|---|
| name | VARCHAR(30) | Example: 2026–2027 |
| start_date / end_date | DATE | Year range |
| status | VARCHAR(20) | PLANNED, ACTIVE, CLOSED |
| is_current | BOOLEAN | Only one row may be true |

## `terms`
Term or semester inside an academic year.

| Column | Type | Meaning |
|---|---|---|
| academic_year_id | BIGINT FK | Parent year |
| name | VARCHAR(50) | Term label |
| start_date / end_date | DATE | Non-overlapping period inside year |
| status | VARCHAR(20) | PLANNED, ACTIVE, CLOSED |

## `classes`
Reusable class/section definitions.

| Column | Type | Meaning |
|---|---|---|
| class_name | VARCHAR(100) | Example: Form 1 |
| section | VARCHAR(30) | Example: A |
| level | VARCHAR(80) | School level |
| room | VARCHAR(80) | Physical room |
| capacity | INTEGER | Positive maximum size |
| status | VARCHAR(20) | ACTIVE, INACTIVE |

## `subjects`
Academic subjects.

| Column | Type | Meaning |
|---|---|---|
| subject_code | VARCHAR(30) | Unique code |
| subject_name | VARCHAR(120) | Name |
| description | VARCHAR(500) | Optional description |
| status | VARCHAR(20) | ACTIVE, INACTIVE |

## `enrollments`
Student placement in a class for a term, including transfer dates.

| Column | Type | Meaning |
|---|---|---|
| student_id | BIGINT FK | Student |
| class_id | BIGINT FK | Class |
| term_id | BIGINT FK | Term |
| enrollment_date | DATE | Effective start |
| end_date | DATE | Optional transfer/end date |
| status | VARCHAR(20) | ACTIVE, COMPLETED, TRANSFERRED, CANCELLED |
| created_by | BIGINT FK | User who enrolled student |

## `teaching_assignments`
Teacher-to-class-to-subject assignment for a term and effective period.

| Column | Type | Meaning |
|---|---|---|
| teacher_id | BIGINT FK | Assigned teacher |
| class_id | BIGINT FK | Assigned class |
| subject_id | BIGINT FK | Assigned subject |
| term_id | BIGINT FK | Term |
| effective_from / effective_to | DATE | Effective period |
| status | VARCHAR(20) | ACTIVE, INACTIVE, COMPLETED |
| created_by | BIGINT FK | Assigning user |

## `attendance_sessions`
One attendance-taking event for one teaching assignment.

| Column | Type | Meaning |
|---|---|---|
| teaching_assignment_id | BIGINT FK | Teacher/class/subject/term context |
| session_date | DATE | Session date |
| start_time / end_time | TIME | Session times |
| lesson_topic | VARCHAR(255) | Optional lesson topic |
| status | VARCHAR(20) | DRAFT, SUBMITTED, LOCKED, CANCELLED |
| created_by | BIGINT FK | Teacher/officer who created it |
| submitted_at / locked_at | TIMESTAMPTZ | Workflow timestamps |

## `attendance_records`
One student's result in one attendance session.

| Column | Type | Meaning |
|---|---|---|
| attendance_session_id | BIGINT FK | Parent session |
| student_id | BIGINT FK | Student |
| attendance_status | VARCHAR(20) | PRESENT, ABSENT, LATE, EXCUSED |
| remarks | VARCHAR(500) | Optional note |
| marked_by | BIGINT FK | User who marked/last corrected it |
| marked_at | TIMESTAMPTZ | Mark/correction time |

## `audit_logs`
Immutable-style application history for important table changes.

| Column | Type | Meaning |
|---|---|---|
| table_name | VARCHAR(100) | Changed table |
| entity_id | BIGINT | Changed row identifier |
| action | VARCHAR(10) | INSERT, UPDATE, DELETE |
| old_values / new_values | JSONB | Before and after snapshots |
| performed_by | BIGINT | Actor ID supplied by application context |
| performed_at | TIMESTAMPTZ | Change time |
| reason | VARCHAR(500) | Business reason |
| client_address | INET | Database client address |
