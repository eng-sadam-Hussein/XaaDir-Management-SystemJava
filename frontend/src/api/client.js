import axios from 'axios'

export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1'
export const BACKEND_ROOT = import.meta.env.VITE_BACKEND_ROOT || 'http://localhost:8080'

const api = axios.create({ baseURL: API_BASE_URL, timeout: 20000, headers: { 'Content-Type': 'application/json' } })

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('xaadir_access_token') || sessionStorage.getItem('xaadir_access_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && !error.config?.url?.includes('/auth/login')) {
      localStorage.removeItem('xaadir_access_token')
      localStorage.removeItem('xaadir_auth_user')
      sessionStorage.removeItem('xaadir_access_token')
      sessionStorage.removeItem('xaadir_auth_user')
      window.dispatchEvent(new CustomEvent('xaadir:unauthorized'))
    }
    const message = error.response?.data?.message || error.response?.data?.error || error.message || 'Request failed'
    return Promise.reject(Object.assign(error, { friendlyMessage: message }))
  },
)

export const unwrap = (response) => response.data?.data
export const apiMessage = (response) => response.data?.message || 'Done successfully'
export default api
