import { forwardRef } from 'react'
import { cx } from '../../utils/format'

const Input = forwardRef(function Input({ className, icon: Icon, ...props }, ref) {
  return <div className="relative">
    {Icon && <Icon size={18} className="pointer-events-none absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400" />}
    <input ref={ref} className={cx('input-base', Icon && 'pl-11', className)} {...props} />
  </div>
})
export default Input
