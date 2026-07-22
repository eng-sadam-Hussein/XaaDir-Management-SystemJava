import { LoaderCircle } from 'lucide-react'
import EmptyState from './EmptyState'
import Pagination from './Pagination'

export default function DataTable({ columns, rows = [], loading = false, keyField = 'id', pageData = null, onPageChange = () => {}, emptyTitle = 'No records found', emptyDescription = 'Create your first record or adjust the filters.' }) {
  return <div className="card overflow-hidden">
    <div className="overflow-x-auto">
      <table className="min-w-full divide-y divide-slate-100 dark:divide-slate-800">
        <thead className="bg-slate-50/80 dark:bg-slate-900/80"><tr>{columns.map((column) => <th key={column.key} className={`whitespace-nowrap px-5 py-3.5 text-left text-xs font-extrabold uppercase tracking-wider text-slate-500 ${column.className || ''}`}>{column.label}</th>)}</tr></thead>
        <tbody className="divide-y divide-slate-100 bg-white dark:divide-slate-800 dark:bg-slate-900">
          {!loading && rows.map((row, index) => <tr key={row[keyField] ?? index} className="transition hover:bg-blue-50/40 dark:hover:bg-slate-800/50">{columns.map((column) => <td key={column.key} className={`whitespace-nowrap px-5 py-4 text-sm text-slate-600 dark:text-slate-300 ${column.cellClassName || ''}`}>{column.render ? column.render(row, index) : row[column.key] ?? '—'}</td>)}</tr>)}
        </tbody>
      </table>
    </div>
    {loading ? <div className="flex min-h-64 items-center justify-center"><LoaderCircle className="animate-spin text-blue-600" size={30} /></div> : !rows.length ? <EmptyState title={emptyTitle} description={emptyDescription} /> : null}
    {!loading && rows.length > 0 && pageData && <Pagination {...pageData} onPageChange={onPageChange} />}
  </div>
}
