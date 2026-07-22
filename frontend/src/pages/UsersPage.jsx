import { KeyRound, MoreHorizontal, Plus, Search, Shield, UserX } from 'lucide-react'
import { useEffect, useState } from 'react'
import { useForm } from 'react-hook-form'
import toast from 'react-hot-toast'
import { userApi } from '../api/services'
import Badge from '../components/ui/Badge'
import Button from '../components/ui/Button'
import ConfirmDialog from '../components/ui/ConfirmDialog'
import DataTable from '../components/ui/DataTable'
import FormField from '../components/ui/FormField'
import Input from '../components/ui/Input'
import Modal from '../components/ui/Modal'
import PageHeader from '../components/ui/PageHeader'
import Select from '../components/ui/Select'
import { ROLE_OPTIONS, USER_STATUSES } from '../data/constants'
import { useDebounce } from '../hooks/useDebounce'
import { formatDateTime, formatStatus } from '../utils/format'

const emptyForm = { fullName: '', username: '', email: '', phone: '', password: '', status: 'ACTIVE', roles: ['ACADEMIC_OFFICER'] }

export default function UsersPage() {
  const [pageData, setPageData] = useState({ content: [], page: 0, totalPages: 1, totalElements: 0 }); const [loading, setLoading] = useState(true)
  const [search, setSearch] = useState(''); const [status, setStatus] = useState(''); const debounced = useDebounce(search)
  const [modal, setModal] = useState(null); const [selected, setSelected] = useState(null); const [confirm, setConfirm] = useState(false); const [resetOpen, setResetOpen] = useState(false); const [saving, setSaving] = useState(false)
  const load = async (page = 0) => { setLoading(true); try { setPageData(await userApi.list({ page, search: debounced || undefined, status: status || undefined, sort: 'fullName,asc' })) } catch (e) { toast.error(e.friendlyMessage) } finally { setLoading(false) } }
  useEffect(() => { load(0) }, [debounced, status])
  const openCreate = () => { setSelected(null); setModal('form') }; const openEdit = (row) => { setSelected(row); setModal('form') }
  const deactivate = async () => { setSaving(true); try { await userApi.deactivate(selected.id); toast.success('User deactivated'); setConfirm(false); load(pageData.page) } catch(e){ toast.error(e.friendlyMessage) } finally { setSaving(false) } }
  const columns = [
    { key: 'name', label: 'User', render: (row) => <div><p className="font-bold text-slate-900 dark:text-white">{row.fullName}</p><p className="mt-1 text-xs text-slate-400">@{row.username}</p></div> },
    { key: 'contact', label: 'Contact', render: (row) => <div><p>{row.email}</p><p className="mt-1 text-xs text-slate-400">{row.phone || 'No phone'}</p></div> },
    { key: 'roles', label: 'Roles', render: (row) => <div className="flex flex-wrap gap-1.5">{row.roles?.map((role) => <span key={role} className="rounded-full bg-blue-50 px-2.5 py-1 text-xs font-bold text-blue-700 dark:bg-blue-500/10 dark:text-blue-300">{formatStatus(role)}</span>)}</div> },
    { key: 'status', label: 'Status', render: (row) => <Badge value={row.status} /> },
    { key: 'lastLoginAt', label: 'Last login', render: (row) => formatDateTime(row.lastLoginAt) },
    { key: 'actions', label: '', render: (row) => <div className="flex justify-end gap-1"><Button size="icon" variant="ghost" title="Edit" onClick={() => openEdit(row)}><MoreHorizontal size={18}/></Button><Button size="icon" variant="ghost" title="Reset password" onClick={() => { setSelected(row); setResetOpen(true) }}><KeyRound size={17}/></Button><Button size="icon" variant="ghost" className="text-rose-500" title="Deactivate" disabled={row.username === 'admin'} onClick={() => { setSelected(row); setConfirm(true) }}><UserX size={17}/></Button></div> },
  ]
  return <div><PageHeader eyebrow="Administration" title="Users & roles" description="Create secure accounts, assign system roles, reset passwords and control access." actions={<Button onClick={openCreate}><Plus size={18}/> Add user</Button>}/>
    <div className="mb-4 grid gap-3 sm:grid-cols-[1fr_220px]"><Input icon={Search} placeholder="Search name, username or email..." value={search} onChange={(e) => setSearch(e.target.value)}/><Select value={status} onChange={(e) => setStatus(e.target.value)}><option value="">All statuses</option>{USER_STATUSES.map((item) => <option key={item}>{item}</option>)}</Select></div>
    <DataTable columns={columns} rows={pageData.content} loading={loading} pageData={pageData} onPageChange={load}/>
    <UserForm open={modal === 'form'} user={selected} onClose={() => setModal(null)} onSaved={() => { setModal(null); load(pageData.page) }}/>
    <ResetPassword open={resetOpen} user={selected} onClose={() => setResetOpen(false)}/>
    <ConfirmDialog open={confirm} onClose={() => setConfirm(false)} onConfirm={deactivate} loading={saving} title="Deactivate user" message={`This will block ${selected?.fullName} from signing in. Existing audit history will be retained.`} confirmLabel="Deactivate"/>
  </div>
}

function UserForm({ open, user, onClose, onSaved }) {
  const isEdit = Boolean(user); const { register, handleSubmit, reset, watch, setValue, formState: { errors, isSubmitting } } = useForm({ defaultValues: emptyForm })
  useEffect(() => { reset(user ? { fullName: user.fullName, username: user.username, email: user.email, phone: user.phone || '', password: '', status: user.status, roles: user.roles || [] } : emptyForm) }, [user, open, reset])
  const roles = watch('roles') || []
  const toggleRole = (role) => setValue('roles', roles.includes(role) ? roles.filter((x) => x !== role) : [...roles, role], { shouldValidate: true })
  const submit = async (data) => {
    try {
      if (isEdit) await userApi.update(user.id, { fullName: data.fullName, email: data.email, phone: data.phone || null, status: data.status, roles: data.roles })
      else await userApi.create({ fullName: data.fullName, username: data.username, email: data.email, phone: data.phone || null, password: data.password, roles: data.roles })
      toast.success(isEdit ? 'User updated' : 'User created'); onSaved()
    } catch (e) { toast.error(e.friendlyMessage) }
  }
  return <Modal open={open} onClose={onClose} title={isEdit ? 'Edit user' : 'Create user account'} subtitle="Role permissions are enforced by the Spring Boot API." footer={<div className="flex justify-end gap-3"><Button variant="secondary" onClick={onClose}>Cancel</Button><Button type="submit" form="user-form" loading={isSubmitting}>{isEdit ? 'Save changes' : 'Create account'}</Button></div>}>
    <form id="user-form" onSubmit={handleSubmit(submit)} className="grid gap-5 sm:grid-cols-2"><FormField label="Full name" required error={errors.fullName?.message}><Input {...register('fullName', { required: 'Full name is required' })}/></FormField><FormField label="Username" required error={errors.username?.message}><Input disabled={isEdit} {...register('username', { required: 'Username is required' })}/></FormField><FormField label="Email" required error={errors.email?.message}><Input type="email" {...register('email', { required: 'Email is required' })}/></FormField><FormField label="Phone"><Input {...register('phone')}/></FormField>{!isEdit && <FormField label="Temporary password" required error={errors.password?.message}><Input type="password" {...register('password', { required: 'Password is required', minLength: { value: 8, message: 'At least 8 characters' } })}/></FormField>}{isEdit && <FormField label="Account status"><Select {...register('status')}>{USER_STATUSES.map((item) => <option key={item}>{item}</option>)}</Select></FormField>}<div className="sm:col-span-2"><FormField label="Roles" required error={!roles.length ? 'Choose at least one role' : ''}><div className="grid gap-3 sm:grid-cols-2">{ROLE_OPTIONS.map((role) => <button key={role} type="button" onClick={() => toggleRole(role)} className={`flex items-center gap-3 rounded-2xl border p-4 text-left transition ${roles.includes(role) ? 'border-blue-500 bg-blue-50 text-blue-700 dark:bg-blue-500/10 dark:text-blue-300' : 'border-slate-200 text-slate-600 hover:border-blue-200 dark:border-slate-700 dark:text-slate-300'}`}><Shield size={18}/><span className="font-bold">{formatStatus(role)}</span></button>)}</div></FormField></div></form>
  </Modal>
}

function ResetPassword({ open, user, onClose }) {
  const { register, handleSubmit, reset, formState: { errors, isSubmitting } } = useForm()
  useEffect(() => { reset() }, [open, reset])
  const submit = async ({ newPassword }) => { try { await userApi.resetPassword(user.id, newPassword); toast.success('Password reset successfully'); onClose() } catch(e){ toast.error(e.friendlyMessage) } }
  return <Modal open={open} onClose={onClose} title="Reset password" subtitle={`Set a new temporary password for ${user?.fullName}.`} size="sm" footer={<div className="flex justify-end gap-3"><Button variant="secondary" onClick={onClose}>Cancel</Button><Button type="submit" form="reset-password" loading={isSubmitting}>Reset password</Button></div>}><form id="reset-password" onSubmit={handleSubmit(submit)}><FormField label="New password" required error={errors.newPassword?.message} hint="Must include uppercase, lowercase, number and special character."><Input type="password" {...register('newPassword', { required: 'Password is required', minLength: { value: 8, message: 'At least 8 characters' } })}/></FormField></form></Modal>
}
