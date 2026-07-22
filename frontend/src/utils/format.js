import { format, parseISO } from 'date-fns'
import { STATUS_LABELS } from '../data/constants'

export const cx = (...classes) => classes.filter(Boolean).join(' ')

export function formatDate(value, pattern = 'MMM d, yyyy') {
  if (!value) return '—'
  try { return format(typeof value === 'string' ? parseISO(value) : value, pattern) } catch { return String(value) }
}

export function formatDateTime(value) {
  return formatDate(value, 'MMM d, yyyy • h:mm a')
}

export function formatTime(value) {
  if (!value) return '—'
  const [hour = '0', minute = '0'] = value.split(':')
  const date = new Date(); date.setHours(Number(hour), Number(minute), 0, 0)
  return format(date, 'h:mm a')
}

export const formatStatus = (value) => STATUS_LABELS[value] || String(value || '—').replaceAll('_', ' ')
export const percentage = (value) => `${Number(value || 0).toFixed(1)}%`
export const initials = (name = '') => name.split(' ').filter(Boolean).slice(0, 2).map((part) => part[0]).join('').toUpperCase() || 'XA'
export const todayISO = () => new Date().toISOString().slice(0, 10)
export const currentTime = () => new Date().toTimeString().slice(0, 5)
export const compactNumber = (value) => new Intl.NumberFormat('en', { notation: 'compact' }).format(Number(value || 0))
