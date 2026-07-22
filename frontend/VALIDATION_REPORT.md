# XaaDir Frontend Validation Report

## API alignment

- Base API: `http://localhost:8080/api/v1`
- Public health: `http://localhost:8080/actuator/health`
- Authorization header: `Bearer <JWT>`
- Integrated controllers: auth, users, roles, teachers, students, academic years, terms, classes, subjects, enrollments, teaching assignments, attendance, reports and system health.

## UX validation

- Login has no application sidebar and uses a centered rounded form.
- App shell is responsive with desktop collapse and mobile drawer.
- Dark and light modes are supported.
- Tables include empty/loading states and pagination.
- Forms show backend errors through toast notifications.
- Attendance supports eligible-student loading and bulk record saving.
- Reports support client-side CSV export.

## Runtime commands

- Development: `npm run dev`
- Production bundle: `npm run build`
- Local URL: `http://localhost:5173`

## Source validation performed during packaging

- All JS/JSX files parsed successfully with the TypeScript JSX parser.
- All relative imports resolve to existing local source files.
- Supplied XaaDir logo was included and optimized for frontend delivery.
- No database password or JWT token is included in frontend source.
- The sandbox npm registry was temporarily unavailable (HTTP 503), so dependency installation and the Vite production build must be executed on the user's computer with `BUILD_FRONTEND.bat`.
