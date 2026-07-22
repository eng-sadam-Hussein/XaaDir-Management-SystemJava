# XaaDir Attendance System — Professional React Frontend

A complete responsive frontend for the XaaDir Spring Boot + PostgreSQL attendance platform.

## Included modules

- Professional rounded login page using the supplied XaaDir logo
- JWT login, token persistence, protected routes and role-aware navigation
- Admin/academic dashboard with live API metrics and charts
- User and role management, password reset and deactivation
- Teachers and students CRUD
- Academic years, terms, classes and subjects
- Enrollments and teaching assignments
- Attendance session creation, bulk marking, submission, locking and corrections
- Student, daily-class and attendance-detail reports with CSV export
- Audit log viewer, database health, profile and password change
- Responsive desktop/tablet/mobile design and dark mode

## Requirements

- Node.js 18+ (your Node 24 installation is supported by the selected toolchain)
- XaaDir Spring Boot backend running on `http://localhost:8080`
- Backend CORS allowing `http://localhost:5173`

## Start on Windows

1. Keep the Spring Boot backend PowerShell window open.
2. Double-click `START_FRONTEND.bat`.
3. Wait for the dependency installation on the first run.
4. Open `http://localhost:5173`.
5. Sign in with the administrator account created through Swagger.

## Manual start

```powershell
cd "PATH\TO\XaaDir-Frontend-Professional"
npm install
npm run dev
```

## Configuration

Local development configuration is already included in `.env`:

```env
VITE_API_BASE_URL=http://localhost:8080/api/v1
VITE_BACKEND_ROOT=http://localhost:8080
```

Use `.env.production` when deploying the API and frontend online.

## Production build

Run `BUILD_FRONTEND.bat` or:

```powershell
npm install
npm run build
```

The production bundle is generated in `dist/`.

## Security notes

- The frontend never connects directly to PostgreSQL; all database access goes through the protected Spring Boot API.
- JWT tokens are attached automatically to Axios requests.
- HTTP 401 responses clear the client session and return the user to login.
- Role restrictions are enforced in both the UI and backend; the backend remains the source of truth.
- Change any credentials or tokens previously shared in logs/chat before deployment.
