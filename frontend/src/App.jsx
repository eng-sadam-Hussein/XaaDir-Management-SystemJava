import { Route, Routes } from 'react-router-dom'
import ProtectedRoute from './components/auth/ProtectedRoute'
import RoleRoute from './components/auth/RoleRoute'
import AppShell from './components/layout/AppShell'
import AcademicsPage from './pages/AcademicsPage'
import AssignmentsPage from './pages/AssignmentsPage'
import AttendancePage from './pages/AttendancePage'
import AuditLogsPage from './pages/AuditLogsPage'
import DashboardPage from './pages/DashboardPage'
import EnrollmentsPage from './pages/EnrollmentsPage'
import LoginPage from './pages/LoginPage'
import NotFoundPage from './pages/NotFoundPage'
import ProfilePage from './pages/ProfilePage'
import ReportsPage from './pages/ReportsPage'
import StudentsPage from './pages/StudentsPage'
import SystemPage from './pages/SystemPage'
import TeachersPage from './pages/TeachersPage'
import UsersPage from './pages/UsersPage'

const adminAcademic = ['ADMIN', 'ACADEMIC_OFFICER']
const attendanceRoles = ['ADMIN', 'ACADEMIC_OFFICER', 'TEACHER']

export default function App() {
  return <Routes>
    <Route path="/login" element={<LoginPage />} />
    <Route element={<ProtectedRoute />}>
      <Route element={<AppShell />}>
        <Route index element={<DashboardPage />} />
        <Route element={<RoleRoute allowed={['ADMIN']} />}><Route path="users" element={<UsersPage />} /><Route path="system" element={<SystemPage />} /></Route>
        <Route element={<RoleRoute allowed={adminAcademic} />}><Route path="teachers" element={<TeachersPage />} /><Route path="students" element={<StudentsPage />} /><Route path="academics" element={<AcademicsPage />} /><Route path="enrollments" element={<EnrollmentsPage />} /><Route path="reports" element={<ReportsPage />} /><Route path="audit" element={<AuditLogsPage />} /></Route>
        <Route element={<RoleRoute allowed={attendanceRoles} />}><Route path="assignments" element={<AssignmentsPage />} /><Route path="attendance" element={<AttendancePage />} /></Route>
        <Route path="profile" element={<ProfilePage />} />
        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Route>
  </Routes>
}
