import { Activity, CalendarCheck2, CheckCircle2, Clock3, GraduationCap, School, UserCheck, Users, XCircle } from 'lucide-react'
import { useEffect, useMemo, useState } from 'react'
import { Area, AreaChart, CartesianGrid, Cell, Legend, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import toast from 'react-hot-toast'
import { assignmentApi, attendanceApi, reportApi } from '../api/services'
import PageHeader from '../components/ui/PageHeader'
import StatCard from '../components/ui/StatCard'
import Badge from '../components/ui/Badge'
import { useAuth } from '../context/AuthContext'
import { formatDate, formatTime, percentage } from '../utils/format'

const pieColors = ['#16a34a', '#ef4444', '#f97316', '#8b5cf6']

export default function DashboardPage() {
  const { user, hasRole } = useAuth(); const teacherOnly = hasRole('TEACHER') && !hasRole('ADMIN', 'ACADEMIC_OFFICER'); const studentOnly = hasRole('STUDENT') && !hasRole('ADMIN', 'ACADEMIC_OFFICER', 'TEACHER')
  const [summary, setSummary] = useState(null); const [daily, setDaily] = useState([]); const [sessions, setSessions] = useState([]); const [assignments, setAssignments] = useState([]); const [loading, setLoading] = useState(true)
  useEffect(() => {
    let active = true
    const load = async () => {
      try {
        if (studentOnly) {
          if (active) { setSummary(null); setDaily([]); setSessions([]) }
        } else if (teacherOnly) {
          const [mine, sessionPage] = await Promise.all([assignmentApi.mine(), attendanceApi.sessions({ size: 8, sort: 'sessionDate,desc' })])
          if (active) { setAssignments(mine || []); setSessions(sessionPage?.content || []) }
        } else {
          const [dashboard, dailyData, sessionPage] = await Promise.all([reportApi.dashboard(), reportApi.dailyClasses({}), attendanceApi.sessions({ size: 6, sort: 'sessionDate,desc' })])
          if (active) { setSummary(dashboard); setDaily(dailyData || []); setSessions(sessionPage?.content || []) }
        }
      } catch (error) { toast.error(error.friendlyMessage || 'Unable to load dashboard') } finally { if (active) setLoading(false) }
    }
    load(); return () => { active = false }
  }, [teacherOnly, studentOnly])
  const attendancePie = useMemo(() => summary ? [
    { name: 'Present', value: summary.todayPresent }, { name: 'Absent', value: summary.todayAbsent }, { name: 'Late', value: summary.todayLate }, { name: 'Excused', value: summary.todayExcused },
  ] : [], [summary])
  const chartData = useMemo(() => daily.slice(-10).map((item) => ({ name: `${formatDate(item.sessionDate, 'MMM d')} • ${item.className}`, present: item.presentCount, absent: item.absentCount, late: item.lateCount, excused: item.excusedCount })), [daily])
  if (studentOnly) return <StudentDashboard user={user} />
  if (teacherOnly) return <TeacherDashboard user={user} assignments={assignments} sessions={sessions} loading={loading} />
  return <div>
    <PageHeader eyebrow="Overview" title={`Good day, ${user?.fullName?.split(' ')[0] || 'Administrator'}`} description="A live overview of your academic operations and attendance performance." />
    <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
      <StatCard icon={GraduationCap} label="Active students" value={loading ? '…' : summary?.activeStudents ?? 0} hint="Currently enrolled learners" tone="blue" />
      <StatCard icon={Users} label="Active teachers" value={loading ? '…' : summary?.activeTeachers ?? 0} hint="Available teaching staff" tone="green" />
      <StatCard icon={School} label="Active classes" value={loading ? '…' : summary?.activeClasses ?? 0} hint={`${summary?.activeSubjects ?? 0} active subjects`} tone="orange" />
      <StatCard icon={CalendarCheck2} label="Today's sessions" value={loading ? '…' : summary?.todaySessions ?? 0} hint={`${percentage(summary?.todayPresentPercentage)} attendance`} tone="violet" />
    </div>
    <div className="mt-6 grid gap-6 xl:grid-cols-[1.45fr_.75fr]">
      <section className="card p-5 sm:p-6"><div className="flex items-start justify-between"><div><h2 className="text-lg font-extrabold text-slate-900 dark:text-white">Attendance trend</h2><p className="mt-1 text-sm text-slate-500">Recent class-by-class attendance activity</p></div><div className="rounded-xl bg-blue-50 p-2.5 text-blue-600 dark:bg-blue-500/10"><Activity size={20} /></div></div><div className="mt-6 h-80">{chartData.length ? <ResponsiveContainer width="100%" height="100%"><AreaChart data={chartData} margin={{ left: -20, right: 8 }}><defs><linearGradient id="presentFill" x1="0" y1="0" x2="0" y2="1"><stop offset="5%" stopColor="#2563eb" stopOpacity={0.35}/><stop offset="95%" stopColor="#2563eb" stopOpacity={0}/></linearGradient></defs><CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#cbd5e1" opacity={0.35}/><XAxis dataKey="name" tick={{ fontSize: 11 }} axisLine={false} tickLine={false}/><YAxis tick={{ fontSize: 11 }} axisLine={false} tickLine={false}/><Tooltip contentStyle={{ borderRadius: 16, border: '1px solid #e2e8f0', boxShadow: '0 18px 50px rgba(15,23,42,.12)' }}/><Legend/><Area type="monotone" dataKey="present" name="Present" stroke="#2563eb" strokeWidth={3} fill="url(#presentFill)"/><Area type="monotone" dataKey="absent" name="Absent" stroke="#ef4444" fill="transparent"/><Area type="monotone" dataKey="late" name="Late" stroke="#f97316" fill="transparent"/></AreaChart></ResponsiveContainer> : <ChartEmpty loading={loading} />}</div></section>
      <section className="card p-5 sm:p-6"><div><h2 className="text-lg font-extrabold text-slate-900 dark:text-white">Today's distribution</h2><p className="mt-1 text-sm text-slate-500">Status breakdown across sessions</p></div><div className="mt-4 h-64">{attendancePie.some((x) => x.value) ? <ResponsiveContainer width="100%" height="100%"><PieChart><Pie data={attendancePie} dataKey="value" nameKey="name" innerRadius={62} outerRadius={94} paddingAngle={4}>{attendancePie.map((_, index) => <Cell key={index} fill={pieColors[index]} />)}</Pie><Tooltip/><Legend verticalAlign="bottom" iconType="circle" /></PieChart></ResponsiveContainer> : <ChartEmpty loading={loading} />}</div><div className="mt-2 grid grid-cols-2 gap-3">{attendancePie.map((item, index) => <div key={item.name} className="rounded-2xl bg-slate-50 p-3 dark:bg-slate-800/70"><div className="flex items-center gap-2"><span className="h-2.5 w-2.5 rounded-full" style={{ backgroundColor: pieColors[index] }}/><span className="text-xs font-semibold text-slate-500">{item.name}</span></div><p className="mt-2 text-xl font-black text-slate-900 dark:text-white">{item.value || 0}</p></div>)}</div></section>
    </div>
    <section className="card mt-6 overflow-hidden"><div className="flex items-center justify-between border-b border-slate-100 px-5 py-4 dark:border-slate-800 sm:px-6"><div><h2 className="font-extrabold text-slate-900 dark:text-white">Recent attendance sessions</h2><p className="mt-1 text-sm text-slate-500">Latest classroom activity recorded in the system</p></div><CalendarCheck2 className="text-blue-600" /></div><SessionList sessions={sessions} loading={loading} /></section>
  </div>
}

function TeacherDashboard({ user, assignments, sessions, loading }) {
  const today = new Date().toISOString().slice(0, 10); const todaySessions = sessions.filter((s) => s.sessionDate === today)
  return <div><PageHeader eyebrow="Teacher workspace" title={`Welcome, ${user?.fullName?.split(' ')[0] || 'Teacher'}`} description="View your teaching assignments, create attendance sessions and complete your daily records."/><div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3"><StatCard icon={School} label="My assignments" value={loading ? '…' : assignments.length} tone="blue"/><StatCard icon={CalendarCheck2} label="Today's sessions" value={loading ? '…' : todaySessions.length} tone="green"/><StatCard icon={CheckCircle2} label="Submitted sessions" value={loading ? '…' : sessions.filter((s) => ['SUBMITTED','LOCKED'].includes(s.status)).length} tone="orange"/></div><section className="card mt-6 overflow-hidden"><div className="border-b border-slate-100 px-6 py-5 dark:border-slate-800"><h2 className="font-extrabold text-slate-900 dark:text-white">My recent sessions</h2></div><SessionList sessions={sessions} loading={loading}/></section></div>
}

function SessionList({ sessions, loading }) {
  if (loading) return <div className="p-8 text-center text-sm text-slate-400">Loading sessions…</div>
  if (!sessions.length) return <div className="p-10 text-center text-sm text-slate-500">No attendance sessions recorded yet.</div>
  return <div className="divide-y divide-slate-100 dark:divide-slate-800">{sessions.map((session) => <div key={session.id} className="flex flex-col gap-4 px-5 py-4 transition hover:bg-slate-50 dark:hover:bg-slate-800/40 sm:flex-row sm:items-center sm:justify-between sm:px-6"><div className="flex items-center gap-4"><div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-blue-50 text-blue-600 dark:bg-blue-500/10"><Clock3 size={20}/></div><div><p className="font-bold text-slate-900 dark:text-white">{session.className} {session.section} · {session.subjectName}</p><p className="mt-1 text-xs text-slate-500">{formatDate(session.sessionDate)} · {formatTime(session.startTime)}–{formatTime(session.endTime)} · {session.teacherName}</p></div></div><Badge value={session.status}/></div>)}</div>
}
function ChartEmpty({ loading }) { return <div className="flex h-full items-center justify-center rounded-2xl border border-dashed border-slate-200 bg-slate-50 text-sm text-slate-400 dark:border-slate-700 dark:bg-slate-800/40">{loading ? 'Loading chart…' : 'No attendance data yet'}</div> }

function StudentDashboard({ user }) { return <div><PageHeader eyebrow="Student account" title={`Welcome, ${user?.fullName?.split(' ')[0] || 'Student'}`} description="Your account is active. Attendance reports for students are managed by authorized academic staff."/><section className="card p-8 text-center"><div className="mx-auto flex h-16 w-16 items-center justify-center rounded-3xl bg-blue-50 text-blue-600 dark:bg-blue-500/10"><GraduationCap size={30}/></div><h2 className="mt-5 text-xl font-extrabold text-slate-900 dark:text-white">Student profile ready</h2><p className="mx-auto mt-2 max-w-lg text-sm leading-6 text-slate-500">Use Profile & security to review your account information and update your password.</p></section></div> }
