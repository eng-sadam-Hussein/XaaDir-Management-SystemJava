import { forwardRef } from 'react'
import { cx } from '../../utils/format'
const Select = forwardRef(function Select({ className, children, ...props }, ref) {
  return <select ref={ref} className={cx('input-base cursor-pointer', className)} {...props}>{children}</select>
})
export default Select
