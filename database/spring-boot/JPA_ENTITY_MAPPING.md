# Spring Data JPA Entity Mapping Plan

| Table | Suggested entity | Important relations |
|---|---|---|
| roles | Role | Many-to-many Users through UserRole |
| users | User | One-to-one Teacher; one-to-many UserRole |
| user_roles | UserRole | Embedded/composite key or surrogate mapping |
| teachers | Teacher | One-to-one User; one-to-many TeachingAssignment |
| students | Student | One-to-many Enrollment and AttendanceRecord |
| academic_years | AcademicYear | One-to-many Term |
| terms | Term | Many-to-one AcademicYear; one-to-many Enrollment and Assignment |
| classes | Classroom | One-to-many Enrollment and Assignment |
| subjects | Subject | One-to-many TeachingAssignment |
| enrollments | Enrollment | Many-to-one Student, Classroom, Term, User(createdBy) |
| teaching_assignments | TeachingAssignment | Many-to-one Teacher, Classroom, Subject, Term, User(createdBy) |
| attendance_sessions | AttendanceSession | Many-to-one TeachingAssignment and User; one-to-many records |
| attendance_records | AttendanceRecord | Many-to-one Session, Student, and User(markedBy) |
| audit_logs | AuditLog | Read-only reporting entity is recommended |

## Enum mapping

Use Java enums with `@Enumerated(EnumType.STRING)` for status columns. The exact database values are documented in `DATABASE_DICTIONARY.md` and enforced by CHECK constraints.

## Timestamp mapping

- PostgreSQL `TIMESTAMPTZ` → Java `OffsetDateTime` or `Instant`
- PostgreSQL `DATE` → Java `LocalDate`
- PostgreSQL `TIME` → Java `LocalTime`

## Identity mapping

```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
```

## Serialization

Use request/response DTOs. Do not expose bidirectional JPA entities directly through REST controllers. This avoids recursive JSON serialization and protects fields such as `passwordHash`.

## Database functions

Spring Data native queries can call:

```sql
SELECT * FROM submit_attendance_session(:sessionId, :userId);
SELECT * FROM lock_attendance_session(:sessionId, :userId);
SELECT * FROM correct_attendance_record(:recordId, :status, :remarks, :userId, :reason);
```

The service layer should remain the main business-logic boundary, while these database functions protect critical integrity when data is changed outside the normal API.
