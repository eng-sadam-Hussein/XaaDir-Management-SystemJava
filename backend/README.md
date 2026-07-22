# XaaDir Attendance Management System — Backend

A complete Spring Boot REST API aligned with the accepted `xaadir_db` PostgreSQL database.

## Technology stack

- Java 21
- Spring Boot 3.5.x
- Maven
- Spring Web
- Spring Data JPA / Hibernate
- PostgreSQL 14+ (tested design target: PostgreSQL 17)
- Spring Security with JWT
- Bean Validation
- Flyway database migrations
- Swagger / OpenAPI

## Included modules

- Authentication: initial administrator, login, current user, password change, logout acknowledgement
- User and role administration
- Teacher account/profile administration
- Student administration
- Academic years and terms
- Classes and subjects
- Student enrollments and transfer/close workflows
- Teaching assignments
- Attendance sessions and bulk attendance records
- Submit, lock, cancel, and authorized correction workflows
- Dashboard and attendance reports
- Database audit-log reporting
- Database compatibility check at startup

## Database alignment

The backend contains the exact accepted database scripts as Flyway migrations:

- `V1__core_schema.sql`
- `V2__indexes_views_functions.sql`
- `V3__seed_reference_data.sql`

For your already-installed `xaadir_db`, Flyway uses `baseline-on-migrate` at version 3. It does not recreate the existing tables. Hibernate uses `ddl-auto: validate`, so the application stops if Java mappings and the database are incompatible.

## Start on Windows

For the fastest setup, open `START_HERE.txt`.


1. Extract the ZIP completely.
2. Confirm PostgreSQL 17 is running and `xaadir_db` exists.
3. Double-click:

```text
RUN_BACKEND.bat
```

4. Enter the PostgreSQL password when requested.
5. The first Maven run downloads dependencies.
6. Open Swagger:

```text
http://localhost:8080/swagger-ui.html
```

Health endpoint:

```text
http://localhost:8080/actuator/health
```

## Create the first administrator

Call this endpoint once, before any user exists:

```http
POST /api/v1/auth/bootstrap-admin
Content-Type: application/json
```

```json
{
  "fullName": "System Administrator",
  "username": "admin",
  "email": "admin@example.com",
  "password": "ChangeMe@2026",
  "phone": "+252600000000"
}
```

After the first user is created, the bootstrap endpoint rejects further requests.

## Login

```http
POST /api/v1/auth/login
Content-Type: application/json
```

```json
{
  "login": "admin",
  "password": "ChangeMe@2026"
}
```

Copy the returned access token and send it in protected requests:

```http
Authorization: Bearer YOUR_TOKEN
```

## Configuration

The launcher sets the required environment variables for the current process. For manual startup, set:

```powershell
$env:XAADIR_DB_URL="jdbc:postgresql://localhost:5432/xaadir_db"
$env:XAADIR_DB_USERNAME="postgres"
$env:XAADIR_DB_PASSWORD="YOUR_DATABASE_PASSWORD"
$env:XAADIR_JWT_SECRET="A_BASE64_SECRET_THAT_DECODES_TO_AT_LEAST_32_BYTES"
mvn spring-boot:run
```

Do not commit real passwords or JWT secrets. `.gitignore` excludes local secret files.

## Build and test

```powershell
mvn clean test
mvn clean package
```

Windows shortcuts are also included: `CHECK_BACKEND.bat` and `BUILD_BACKEND.bat`.

The packaged application appears in:

```text
target/xaadir-backend-1.0.0.jar
```

Run the JAR with the same environment variables:

```powershell
java -jar target/xaadir-backend-1.0.0.jar
```

## Main API prefixes

| Module | Prefix |
|---|---|
| Authentication | `/api/v1/auth` |
| Users | `/api/v1/users` |
| Teachers | `/api/v1/teachers` |
| Students | `/api/v1/students` |
| Academic years | `/api/v1/academic-years` |
| Terms | `/api/v1/terms` |
| Classes | `/api/v1/classes` |
| Subjects | `/api/v1/subjects` |
| Enrollments | `/api/v1/enrollments` |
| Teaching assignments | `/api/v1/teaching-assignments` |
| Attendance | `/api/v1/attendance` |
| Reports | `/api/v1/reports` |
| System checks | `/api/v1/system` |

See `docs/API_ENDPOINTS.md` for the full route list.
