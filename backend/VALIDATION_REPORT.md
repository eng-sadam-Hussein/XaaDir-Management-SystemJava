# XaaDir Backend Validation Report

- Checks passed: **43/43**
- Checks failed: **0**

## Results

- PASS — `file:pom.xml`
- PASS — `file:README.md`
- PASS — `file:START_HERE.txt`
- PASS — `file:RUN_BACKEND.bat`
- PASS — `file:CHECK_BACKEND.bat`
- PASS — `file:BUILD_BACKEND.bat`
- PASS — `file:src/main/resources/application.yml`
- PASS — `pom.xml parses`
- PASS — `src/main/resources/application.yml parses`
- PASS — `src/main/resources/application-test.yml parses`
- PASS — `Postman collection parses`
- PASS — `Java source files >= 100` — 101
- PASS — `Java brace/end checks` — []
- PASS — `Local imports resolve` — []
- PASS — `Exact 14 database tables` — ['academic_years', 'attendance_records', 'attendance_sessions', 'audit_logs', 'classes', 'enrollments', 'roles', 'students', 'subjects', 'teachers', 'teaching_assignments', 'terms', 'user_roles', 'users']
- PASS — `All database tables have entity mappings` — missing=[] extra=[]
- PASS — `Exact five reporting views` — ['v_attendance_details', 'v_current_enrollments', 'v_daily_class_attendance_summary', 'v_student_attendance_summary', 'v_teaching_assignment_details']
- PASS — `function:submit_attendance_session`
- PASS — `function:lock_attendance_session`
- PASS — `function:correct_attendance_record`
- PASS — `DB password supplied by environment`
- PASS — `JWT secret supplied by environment`
- PASS — `Hibernate validates schema`
- PASS — `Flyway baseline enabled`
- PASS — `Stateless security`
- PASS — `JWT filter installed`
- PASS — `Method security enabled`
- PASS — `Controller modules >= 14` — 14
- PASS — `Service modules >= 14` — 14
- PASS — `Repositories = 14` — 14
- PASS — `route:/api/v1/auth`
- PASS — `route:/api/v1/users`
- PASS — `route:/api/v1/teachers`
- PASS — `route:/api/v1/students`
- PASS — `route:/api/v1/attendance`
- PASS — `route:/api/v1/reports`
- PASS — `Protected database functions called`
- PASS — `Password hash excluded from UserResponse`
- PASS — `Windows PowerShell 5.1 compatible RNG`
- PASS — `Launcher prompts secure DB password`
- PASS — `Launcher generates local JWT secret`
- PASS — `Windows batch calls mvn.cmd safely`
- PASS — `INET mapped to InetAddress`

## Validation scope

- XML, YAML, and Postman JSON parsing
- Java source structural checks and local import resolution
- Exact 14-table entity coverage
- Five reporting views and protected attendance functions
- Security, environment-secret, and database-alignment checks
- Windows launcher compatibility checks

## Live verification required

Full Maven dependency resolution and a live PostgreSQL startup cannot be executed inside this artifact environment because Maven Central and the user’s local `xaadir_db` are unavailable here. On the target Windows computer, run `CHECK_BACKEND.bat`, then `RUN_BACKEND.bat`.
