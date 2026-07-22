export default function FormField({ label, required = false, error = null, hint = null, children }) {
  return <label className="block space-y-2">
    {label && <span className="text-sm font-semibold text-slate-700 dark:text-slate-200">{label}{required && <span className="ml-1 text-rose-500">*</span>}</span>}
    {children}
    {error ? <span className="block text-xs font-medium text-rose-600">{error}</span> : hint ? <span className="block text-xs text-slate-500">{hint}</span> : null}
  </label>
}
