# Database Alignment

The backend maps every accepted table:

1. `roles` → `Role`
2. `users` → `User`
3. `user_roles` → `UserRole` with composite key
4. `teachers` → `Teacher`
5. `students` → `Student`
6. `academic_years` → `AcademicYear`
7. `terms` → `Term`
8. `classes` → `Classroom`
9. `subjects` → `Subject`
10. `enrollments` → `Enrollment`
11. `teaching_assignments` → `TeachingAssignment`
12. `attendance_sessions` → `AttendanceSession`
13. `attendance_records` → `AttendanceRecord`
14. `audit_logs` → read-only `AuditLog`

The application also uses all five reporting views and these protected functions:

- `submit_attendance_session`
- `lock_attendance_session`
- `correct_attendance_record`

`DatabaseCompatibilityVerifier` checks required tables, views, and functions every time the application starts.
