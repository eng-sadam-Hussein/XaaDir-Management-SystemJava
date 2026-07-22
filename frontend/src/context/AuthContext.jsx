import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { authApi } from '../api/services'

const AuthContext = createContext(null)
const TOKEN_KEY = 'xaadir_access_token'
const USER_KEY = 'xaadir_auth_user'

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem(USER_KEY) || sessionStorage.getItem(USER_KEY) || 'null') } catch { return null }
  })
  const [loading, setLoading] = useState(Boolean(localStorage.getItem(TOKEN_KEY) || sessionStorage.getItem(TOKEN_KEY)))

  const clearSession = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
    sessionStorage.removeItem(TOKEN_KEY)
    sessionStorage.removeItem(USER_KEY)
    setUser(null)
  }, [])

  const refreshMe = useCallback(async () => {
    if (!localStorage.getItem(TOKEN_KEY) && !sessionStorage.getItem(TOKEN_KEY)) { setLoading(false); return null }
    try {
      const data = await authApi.me()
      setUser(data); localStorage.setItem(USER_KEY, JSON.stringify(data)); return data
    } catch {
      clearSession(); return null
    } finally { setLoading(false) }
  }, [clearSession])

  useEffect(() => { refreshMe() }, [refreshMe])
  useEffect(() => {
    const handler = () => clearSession()
    window.addEventListener('xaadir:unauthorized', handler)
    return () => window.removeEventListener('xaadir:unauthorized', handler)
  }, [clearSession])

  const login = useCallback(async (credentials, remember = true) => {
    const data = await authApi.login(credentials)
    const storage = remember ? localStorage : sessionStorage
    storage.setItem(TOKEN_KEY, data.accessToken)
    storage.setItem(USER_KEY, JSON.stringify(data.user))
    setUser(data.user)
    return data
  }, [])

  const logout = useCallback(async () => {
    try { await authApi.logout() } catch { /* client logout still applies */ }
    clearSession()
  }, [clearSession])

  const roles = user?.roles || []
  const hasRole = useCallback((...allowed) => allowed.some((role) => roles.includes(role)), [roles])
  const value = useMemo(() => ({ user, roles, loading, login, logout, refreshMe, hasRole, isAuthenticated: Boolean(user) }), [user, roles, loading, login, logout, refreshMe, hasRole])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export const useAuth = () => useContext(AuthContext)
