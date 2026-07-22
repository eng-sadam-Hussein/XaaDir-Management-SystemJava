import { AlertTriangle } from 'lucide-react'
import Modal from './Modal'
import Button from './Button'
export default function ConfirmDialog({ open, onClose, onConfirm, title = 'Confirm action', message, confirmLabel = 'Confirm', loading, danger = true }) {
  return <Modal open={open} onClose={onClose} title={title} size="sm" footer={<div className="flex justify-end gap-3"><Button variant="secondary" onClick={onClose}>Cancel</Button><Button variant={danger ? 'danger' : 'primary'} loading={loading} onClick={onConfirm}>{confirmLabel}</Button></div>}>
    <div className="flex gap-4"><div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl bg-amber-100 text-amber-700"><AlertTriangle /></div><p className="pt-1 text-sm leading-6 text-slate-600 dark:text-slate-300">{message}</p></div>
  </Modal>
}
