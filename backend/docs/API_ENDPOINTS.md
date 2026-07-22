# API Endpoints

Base URL: `http://localhost:8080/api/v1`

## Authentication

- `POST /auth/bootstrap-admin` — create the first administrator only when no users exist
- `POST /auth/login` — authenticate with username or email
- `GET /auth/me` — current account
- `PUT /auth/change-password` — change own password
- `POST /auth/logout` — client logout acknowledgement

## Users and roles

- `GET /users`
- `GET /users/{id}`
- `POST /users`
- `PUT /users/{id}`
- `PATCH /users/{id}/reset-password`
- `DELETE /users/{id}` — soft deactivation
- `GET /roles`

## Teachers

- `GET /teachers`
- `GET /teachers/me`
- `GET /teachers/{id}`
- `POST /teachers`
- `PUT /teachers/{id}`
- `DELETE /teachers/{id}` — soft deactivation

## Students

- `GET /students`
- `GET /students/{id}`
- `POST /students`
- `PUT /students/{id}`
- `DELETE /students/{id}` — marks student as withdrawn

## Academic setup

- `GET|POST /academic-years`
- `GET|PUT /academic-years/{id}`
- `PATCH /academic-years/{id}/current`
- `GET|POST /terms`
- `GET|PUT /terms/{id}`
- `GET|POST /classes`
- `GET|PUT|DELETE /classes/{id}`
- `GET|POST /subjects`
- `GET|PUT|DELETE /subjects/{id}`

## Enrollments

- `GET|POST /enrollments`
- `GET|PUT /enrollments/{id}`
- `PATCH /enrollments/{id}/status`

## Teaching assignments

- `GET|POST /teaching-assignments`
- `GET /teaching-assignments/mine`
- `GET|PUT|DELETE /teaching-assignments/{id}`

## Attendance

- `GET|POST /attendance/sessions`
- `GET|PUT|DELETE /attendance/sessions/{id}`
- `GET /attendance/sessions/{id}/eligible-students`
- `PUT /attendance/sessions/{id}/records`
- `POST /attendance/sessions/{id}/submit`
- `POST /attendance/sessions/{id}/lock`
- `PATCH /attendance/records/{recordId}/correct`

## Reports

- `GET /reports/dashboard`
- `GET /reports/student-attendance`
- `GET /reports/daily-classes`
- `GET /reports/attendance-details`
- `GET /reports/audit-logs`

## System

- `GET /system/database-health`
- `GET /actuator/health`
- `GET /swagger-ui.html`
