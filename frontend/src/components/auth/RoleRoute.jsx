import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
export default function RoleRoute({ allowed }) {
  const { roles } = useAuth()
  return allowed.some((role) => roles.includes(role)) ? <Outlet /> : <Navigate to="/" replace />
}
