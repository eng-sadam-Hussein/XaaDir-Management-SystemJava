import axios from 'axios'
import api, { BACKEND_ROOT, unwrap } from './client'

const pageable = (params = {}) => ({ page: 0, size: 20, ...params })

export const authApi = {
  login: async (payload) => unwrap(await api.post('/auth/login', payload)),
  me: async () => unwrap(await api.get('/auth/me')),
  changePassword: (payload) => api.put('/auth/change-password', payload),
  logout: () => api.post('/auth/logout'),
}

export const healthApi = {
  public: async () => (await axios.get(`${BACKEND_ROOT}/actuator/health`, { timeout: 5000 })).data,
  database: async () => unwrap(await api.get('/system/database-health')),
}

export const userApi = {
  list: async (params) => unwrap(await api.get('/users', { params: pageable(params) })),
  get: async (id) => unwrap(await api.get(`/users/${id}`)),
  create: (payload) => api.post('/users', payload), update: (id, payload) => api.put(`/users/${id}`, payload),
  deactivate: (id) => api.delete(`/users/${id}`), resetPassword: (id, newPassword) => api.patch(`/users/${id}/reset-password`, { newPassword }),
  roles: async () => unwrap(await api.get('/roles')),
}

export const teacherApi = {
  list: async (params) => unwrap(await api.get('/teachers', { params: pageable(params) })), get: async (id) => unwrap(await api.get(`/teachers/${id}`)),
  me: async () => unwrap(await api.get('/teachers/me')), create: (payload) => api.post('/teachers', payload),
  update: (id, payload) => api.put(`/teachers/${id}`, payload), deactivate: (id) => api.delete(`/teachers/${id}`),
}

export const studentApi = {
  list: async (params) => unwrap(await api.get('/students', { params: pageable(params) })), get: async (id) => unwrap(await api.get(`/students/${id}`)),
  create: (payload) => api.post('/students', payload), update: (id, payload) => api.put(`/students/${id}`, payload), withdraw: (id) => api.delete(`/students/${id}`),
}

export const academicApi = {
  years: async () => unwrap(await api.get('/academic-years')), createYear: (payload) => api.post('/academic-years', payload), updateYear: (id, payload) => api.put(`/academic-years/${id}`, payload), setCurrentYear: (id) => api.patch(`/academic-years/${id}/current`),
  terms: async (academicYearId) => unwrap(await api.get('/terms', { params: academicYearId ? { academicYearId } : {} })), createTerm: (payload) => api.post('/terms', payload), updateTerm: (id, payload) => api.put(`/terms/${id}`, payload), activateTerm: (id) => api.patch(`/terms/${id}/activate`),
  classes: async (params) => unwrap(await api.get('/classes', { params: pageable(params) })), createClass: (payload) => api.post('/classes', payload), updateClass: (id, payload) => api.put(`/classes/${id}`, payload), deactivateClass: (id) => api.delete(`/classes/${id}`),
  subjects: async (params) => unwrap(await api.get('/subjects', { params: pageable(params) })), createSubject: (payload) => api.post('/subjects', payload), updateSubject: (id, payload) => api.put(`/subjects/${id}`, payload), deactivateSubject: (id) => api.delete(`/subjects/${id}`),
}

export const enrollmentApi = {
  list: async (params) => unwrap(await api.get('/enrollments', { params: pageable(params) })), create: (payload) => api.post('/enrollments', payload), update: (id, payload) => api.put(`/enrollments/${id}`, payload),
  changeStatus: (id, status, endDate) => api.patch(`/enrollments/${id}/status`, null, { params: { status, ...(endDate ? { endDate } : {}) } }),
}

export const assignmentApi = {
  list: async (params) => unwrap(await api.get('/teaching-assignments', { params: pageable(params) })), mine: async () => unwrap(await api.get('/teaching-assignments/mine')),
  create: (payload) => api.post('/teaching-assignments', payload), update: (id, payload) => api.put(`/teaching-assignments/${id}`, payload), deactivate: (id) => api.delete(`/teaching-assignments/${id}`),
}

export const attendanceApi = {
  sessions: async (params) => unwrap(await api.get('/attendance/sessions', { params: pageable(params) })), get: async (id) => unwrap(await api.get(`/attendance/sessions/${id}`)),
  create: (payload) => api.post('/attendance/sessions', payload), update: (id, payload) => api.put(`/attendance/sessions/${id}`, payload), cancel: (id) => api.delete(`/attendance/sessions/${id}`),
  eligible: async (id) => unwrap(await api.get(`/attendance/sessions/${id}/eligible-students`)), saveRecords: (id, records) => api.put(`/attendance/sessions/${id}/records`, { records }),
  deleteRecord: (sessionId, studentId) => api.delete(`/attendance/sessions/${sessionId}/records/${studentId}`), submit: (id) => api.post(`/attendance/sessions/${id}/submit`), lock: (id) => api.post(`/attendance/sessions/${id}/lock`),
  correct: (recordId, payload) => api.patch(`/attendance/records/${recordId}/correct`, payload),
}

export const reportApi = {
  dashboard: async () => unwrap(await api.get('/reports/dashboard')), studentAttendance: async (params) => unwrap(await api.get('/reports/student-attendance', { params })),
  dailyClasses: async (params) => unwrap(await api.get('/reports/daily-classes', { params })), attendanceDetails: async (params) => unwrap(await api.get('/reports/attendance-details', { params })),
  audits: async (params) => unwrap(await api.get('/reports/audit-logs', { params: pageable({ size: 50, ...params }) })),
}
