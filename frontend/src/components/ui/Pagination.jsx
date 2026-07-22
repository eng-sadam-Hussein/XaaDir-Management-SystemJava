import { ChevronLeft, ChevronRight } from 'lucide-react'
import Button from './Button'
export default function Pagination({ page = 0, totalPages = 1, totalElements = 0, onPageChange }) {
  if (totalPages <= 1) return <div className="px-5 py-4 text-sm text-slate-500">{totalElements} record{totalElements === 1 ? '' : 's'}</div>
  return <div className="flex flex-col gap-3 border-t border-slate-100 px-5 py-4 dark:border-slate-800 sm:flex-row sm:items-center sm:justify-between"><p className="text-sm text-slate-500">Page <strong className="text-slate-800 dark:text-slate-200">{page + 1}</strong> of {totalPages} · {totalElements} records</p><div className="flex gap-2"><Button size="sm" variant="outline" disabled={page <= 0} onClick={() => onPageChange(page - 1)}><ChevronLeft size={16} /> Previous</Button><Button size="sm" variant="outline" disabled={page >= totalPages - 1} onClick={() => onPageChange(page + 1)}>Next <ChevronRight size={16} /></Button></div></div>
}
