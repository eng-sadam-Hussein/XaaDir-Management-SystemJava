import { useEffect } from 'react'
import { X } from 'lucide-react'
import { createPortal } from 'react-dom'
import { cx } from '../../utils/format'

export default function Modal({ open, onClose, title, subtitle = null, children, size = 'lg', footer = null }) {
  useEffect(() => {
    if (!open) return undefined
    const previous = document.body.style.overflow; document.body.style.overflow = 'hidden'
    const handler = (event) => event.key === 'Escape' && onClose?.()
    window.addEventListener('keydown', handler)
    return () => { document.body.style.overflow = previous; window.removeEventListener('keydown', handler) }
  }, [open, onClose])
  if (!open) return null
  const sizes = { sm: 'max-w-md', md: 'max-w-xl', lg: 'max-w-3xl', xl: 'max-w-5xl', full: 'max-w-7xl' }
  return createPortal(<div className="fixed inset-0 z-[100] flex items-center justify-center p-4 sm:p-6">
    <button aria-label="Close modal" className="absolute inset-0 bg-slate-950/55 backdrop-blur-sm" onClick={onClose} />
    <section className={cx('relative flex max-h-[92vh] w-full flex-col overflow-hidden rounded-3xl border border-white/10 bg-white shadow-float dark:bg-slate-900', sizes[size])}>
      <header className="flex items-start justify-between border-b border-slate-100 px-5 py-4 dark:border-slate-800 sm:px-6">
        <div><h2 className="text-xl font-bold text-slate-900 dark:text-white">{title}</h2>{subtitle && <p className="mt-1 text-sm text-slate-500">{subtitle}</p>}</div>
        <button onClick={onClose} className="rounded-xl p-2 text-slate-400 transition hover:bg-slate-100 hover:text-slate-700 dark:hover:bg-slate-800"><X size={20} /></button>
      </header>
      <div className="overflow-y-auto p-5 sm:p-6">{children}</div>
      {footer && <footer className="border-t border-slate-100 bg-slate-50/70 px-5 py-4 dark:border-slate-800 dark:bg-slate-900 sm:px-6">{footer}</footer>}
    </section>
  </div>, document.body)
}
