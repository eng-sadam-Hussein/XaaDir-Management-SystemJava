import { Inbox } from 'lucide-react'
export default function EmptyState({ title = 'No records found', description = 'Create your first record or adjust the filters.' }) {
  return <div className="flex min-h-64 flex-col items-center justify-center px-6 text-center"><div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-slate-100 text-slate-400 dark:bg-slate-800"><Inbox /></div><h3 className="mt-4 font-bold text-slate-800 dark:text-white">{title}</h3><p className="mt-1 max-w-sm text-sm text-slate-500">{description}</p></div>
}
