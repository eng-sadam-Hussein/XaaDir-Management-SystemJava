import { BriefcaseBusiness, MoreHorizontal, Plus, Search, UserX } from 'lucide-react'
import { useEffect, useState } from 'react'
import { useForm } from 'react-hook-form'
import toast from 'react-hot-toast'
import { teacherApi } from '../api/services'
import Badge from '../components/ui/Badge'
import Button from '../components/ui/Button'
import ConfirmDialog from '../components/ui/ConfirmDialog'
import DataTable from '../components/ui/DataTable'
import FormField from '../components/ui/FormField'
import Input from '../components/ui/Input'
import Modal from '../components/ui/Modal'
import PageHeader from '../components/ui/PageHeader'
import Select from '../components/ui/Select'
import { TEACHER_STATUSES } from '../data/constants'
import { useAuth } from '../context/AuthContext'
import { useDebounce } from '../hooks/useDebounce'
import { formatDate } from '../utils/format'

const defaults = { fullName: '', username: '', email: '', password: '', phone: '', employeeNumber: '', specialization: '', hireDate: '', status: 'ACTIVE' }

export default function TeachersPage() {
  const { hasRole } = useAuth(); const canManage = hasRole('ADMIN')
  const [data, setData] = useState({ content: [], page: 0, totalPages: 1, totalElements: 0 }); const [loading, setLoading] = useState(true)
  const [search, setSearch] = useState(''); const [status, setStatus] = useState(''); const debounced = useDebounce(search); const [selected, setSelected] = useState(null); const [formOpen, setFormOpen] = useState(false); const [confirm, setConfirm] = useState(false); const [saving, setSaving] = useState(false)
  const load = async (page = 0) => { setLoading(true); try { setData(await teacherApi.list({ page, search: debounced || undefined, status: status || undefined, sort: 'id,desc' })) } catch(e){ toast.error(e.friendlyMessage) } finally { setLoading(false) } }
  useEffect(() => { load(0) }, [debounced, status])
  const remove = async () => { setSaving(true); try { await teacherApi.deactivate(selected.id); toast.success('Teacher deactivated'); setConfirm(false); load(data.page) } catch(e){ toast.error(e.friendlyMessage) } finally { setSaving(false) } }
  const columns = [
    { key: 'teacher', label: 'Teacher', render: (r) => <div><p className="font-bold text-slate-900 dark:text-white">{r.fullName}</p><p className="mt-1 text-xs text-slate-400">@{r.username} · {r.employeeNumber}</p></div> },
    { key: 'contact', label: 'Contact', render: (r) => <div><p>{r.email}</p><p className="mt-1 text-xs text-slate-400">{r.phone || 'No phone'}</p></div> },
    { key: 'specialization', label: 'Specialization', render: (r) => r.specialization || 'General' },
    { key: 'hireDate', label: 'Hire date', render: (r) => formatDate(r.hireDate) },
    { key: 'status', label: 'Status', render: (r) => <Badge value={r.status}/> },
    { key: 'actions', label: '', render: (r) => canManage ? <div className="flex justify-end gap-1"><Button size="icon" variant="ghost" onClick={() => { setSelected(r); setFormOpen(true) }}><MoreHorizontal size={18}/></Button><Button size="icon" variant="ghost" className="text-rose-500" onClick={() => { setSelected(r); setConfirm(true) }}><UserX size={17}/></Button></div> : null },
  ]
  return <div><PageHeader eyebrow="People" title="Teachers" description="Maintain professional teacher profiles and connect staff to teaching assignments." actions={canManage && <Button onClick={() => { setSelected(null); setFormOpen(true) }}><Plus size={18}/> Add teacher</Button>}/><div className="mb-4 grid gap-3 sm:grid-cols-[1fr_220px]"><Input icon={Search} placeholder="Search teacher or employee number..." value={search} onChange={(e)=>setSearch(e.target.value)}/><Select value={status} onChange={(e)=>setStatus(e.target.value)}><option value="">All statuses</option>{TEACHER_STATUSES.map((s)=><option key={s}>{s}</option>)}</Select></div><DataTable columns={columns} rows={data.content} loading={loading} pageData={data} onPageChange={load}/><TeacherForm open={formOpen} teacher={selected} onClose={()=>setFormOpen(false)} onSaved={()=>{setFormOpen(false);load(data.page)}}/><ConfirmDialog open={confirm} onClose={()=>setConfirm(false)} onConfirm={remove} loading={saving} title="Deactivate teacher" message={`Deactivate ${selected?.fullName}? Their history will remain available.`} confirmLabel="Deactivate"/></div>
}

function TeacherForm({ open, teacher, onClose, onSaved }) {
  const edit = Boolean(teacher); const { register, handleSubmit, reset, formState:{ errors, isSubmitting } } = useForm({ defaultValues: defaults })
  useEffect(()=>{ reset(teacher ? { ...teacher, password: '', hireDate: teacher.hireDate || '' } : defaults) },[teacher,open,reset])
  const submit = async (values) => { try { const payload = { ...values, phone: values.phone || null, specialization: values.specialization || null, hireDate: values.hireDate || null }; if(edit){ delete payload.username; delete payload.password; await teacherApi.update(teacher.id,payload) } else { delete payload.status; await teacherApi.create(payload) } toast.success(edit?'Teacher updated':'Teacher created');onSaved() }catch(e){toast.error(e.friendlyMessage)} }
  return <Modal open={open} onClose={onClose} title={edit?'Edit teacher':'Create teacher'} subtitle="A teacher account is created and secured with the TEACHER role." footer={<div className="flex justify-end gap-3"><Button variant="secondary" onClick={onClose}>Cancel</Button><Button form="teacher-form" type="submit" loading={isSubmitting}>{edit?'Save changes':'Create teacher'}</Button></div>}><form id="teacher-form" onSubmit={handleSubmit(submit)} className="grid gap-5 sm:grid-cols-2"><FormField label="Full name" required error={errors.fullName?.message}><Input {...register('fullName',{required:'Required'})}/></FormField><FormField label="Employee number" required error={errors.employeeNumber?.message}><Input {...register('employeeNumber',{required:'Required'})}/></FormField><FormField label="Username" required error={errors.username?.message}><Input disabled={edit} {...register('username',{required:'Required'})}/></FormField><FormField label="Email" required error={errors.email?.message}><Input type="email" {...register('email',{required:'Required'})}/></FormField>{!edit&&<FormField label="Temporary password" required error={errors.password?.message}><Input type="password" {...register('password',{required:'Required',minLength:{value:8,message:'At least 8 characters'}})}/></FormField>}<FormField label="Phone"><Input {...register('phone')}/></FormField><FormField label="Specialization"><Input icon={BriefcaseBusiness} {...register('specialization')}/></FormField><FormField label="Hire date"><Input type="date" {...register('hireDate')}/></FormField>{edit&&<FormField label="Status"><Select {...register('status')}>{TEACHER_STATUSES.map((s)=><option key={s}>{s}</option>)}</Select></FormField>}</form></Modal>
}
