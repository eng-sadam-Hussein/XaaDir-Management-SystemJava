import { NavLink } from 'react-router-dom'
import { BarChart3, BookOpenCheck, CalendarCheck2, ChevronLeft, ClipboardList, Database, FileBarChart2, GraduationCap, LayoutDashboard, ListChecks, School, Settings2, ShieldCheck, UserCog, Users, X } from 'lucide-react'
import logo from '../../assets/xaadir-logo.png'
import { useAuth } from '../../context/AuthContext'
import { cx } from '../../utils/format'

const nav = [
  { to: '/', label: 'Dashboard', icon: LayoutDashboard, roles: ['ADMIN', 'ACADEMIC_OFFICER', 'TEACHER', 'STUDENT'], end: true },
  { to: '/users', label: 'Users & roles', icon: UserCog, roles: ['ADMIN'] },
  { to: '/teachers', label: 'Teachers', icon: Users, roles: ['ADMIN', 'ACADEMIC_OFFICER'] },
  { to: '/students', label: 'Students', icon: GraduationCap, roles: ['ADMIN', 'ACADEMIC_OFFICER'] },
  { to: '/academics', label: 'Academic setup', icon: School, roles: ['ADMIN', 'ACADEMIC_OFFICER'] },
  { to: '/enrollments', label: 'Enrollments', icon: BookOpenCheck, roles: ['ADMIN', 'ACADEMIC_OFFICER'] },
  { to: '/assignments', label: 'Assignments', icon: ClipboardList, roles: ['ADMIN', 'ACADEMIC_OFFICER', 'TEACHER'] },
  { to: '/attendance', label: 'Attendance', icon: CalendarCheck2, roles: ['ADMIN', 'ACADEMIC_OFFICER', 'TEACHER'] },
  { to: '/reports', label: 'Reports', icon: FileBarChart2, roles: ['ADMIN', 'ACADEMIC_OFFICER'] },
  { to: '/audit', label: 'Audit logs', icon: ListChecks, roles: ['ADMIN', 'ACADEMIC_OFFICER'] },
  { to: '/system', label: 'System health', icon: Database, roles: ['ADMIN'] },
  { to: '/profile', label: 'Profile & security', icon: Settings2, roles: ['ADMIN', 'ACADEMIC_OFFICER', 'TEACHER', 'STUDENT'] },
]

export default function Sidebar({ collapsed, setCollapsed, mobileOpen, setMobileOpen }) {
  const { roles } = useAuth()
  const items = nav.filter((item) => item.roles.some((role) => roles.includes(role)))
  return <>
    {mobileOpen && <button className="fixed inset-0 z-40 bg-slate-950/50 backdrop-blur-sm lg:hidden" onClick={() => setMobileOpen(false)} />}
    <aside className={cx('fixed inset-y-0 left-0 z-50 flex flex-col border-r border-slate-200/80 bg-white/95 shadow-xl shadow-slate-900/5 backdrop-blur-xl transition-all duration-300 dark:border-slate-800 dark:bg-slate-950/95 lg:translate-x-0', collapsed ? 'lg:w-24' : 'lg:w-72', mobileOpen ? 'translate-x-0 w-72' : '-translate-x-full w-72')}>
      <div className="flex h-20 items-center justify-between border-b border-slate-100 px-5 dark:border-slate-800">
        <div className={cx('flex items-center gap-3 overflow-hidden', collapsed && 'lg:justify-center lg:w-full')}>
          <div className="flex h-12 w-12 shrink-0 items-center justify-center overflow-hidden rounded-2xl bg-white p-1 shadow-md ring-1 ring-slate-100"><img src={logo} alt="XaaDir" className="h-full w-full object-contain" /></div>
          <div className={cx('min-w-0 transition-opacity', collapsed && 'lg:hidden')}><p className="truncate text-lg font-black tracking-tight text-slate-900 dark:text-white">XaaDir</p><p className="truncate text-[10px] font-bold uppercase tracking-[0.19em] text-slate-400">Attendance System</p></div>
        </div>
        <button className="rounded-xl p-2 text-slate-500 hover:bg-slate-100 dark:hover:bg-slate-800 lg:hidden" onClick={() => setMobileOpen(false)}><X size={19} /></button>
      </div>
      <div className="px-4 pt-5"><div className={cx('rounded-2xl bg-gradient-to-br from-blue-600 via-blue-600 to-emerald-500 p-4 text-white shadow-lg shadow-blue-600/20', collapsed && 'lg:p-3')}><div className="flex items-center gap-3"><ShieldCheck className="shrink-0" size={22} /><div className={cx(collapsed && 'lg:hidden')}><p className="text-sm font-bold">Secure workspace</p><p className="mt-0.5 text-xs text-white/70">JWT protected session</p></div></div></div></div>
      <nav className="mt-5 flex-1 space-y-1.5 overflow-y-auto px-3 pb-6">
        {items.map(({ to, label, icon: Icon, end }) => <NavLink key={to} to={to} end={end} onClick={() => setMobileOpen(false)} className={({ isActive }) => cx('group flex h-12 items-center gap-3 rounded-2xl px-3.5 text-sm font-semibold transition', isActive ? 'bg-blue-600 text-white shadow-lg shadow-blue-600/20' : 'text-slate-600 hover:bg-slate-100 hover:text-slate-950 dark:text-slate-300 dark:hover:bg-slate-800 dark:hover:text-white', collapsed && 'lg:justify-center')} title={collapsed ? label : undefined}>
          <Icon size={20} className="shrink-0" /><span className={cx('truncate', collapsed && 'lg:hidden')}>{label}</span>
        </NavLink>)}
      </nav>
      <button onClick={() => setCollapsed((value) => !value)} className="hidden h-14 items-center justify-center border-t border-slate-100 text-slate-400 transition hover:bg-slate-50 hover:text-blue-600 dark:border-slate-800 dark:hover:bg-slate-900 lg:flex"><ChevronLeft size={20} className={cx('transition-transform', collapsed && 'rotate-180')} /></button>
    </aside>
  </>
}
