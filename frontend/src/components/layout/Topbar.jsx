import { Bell, LogOut, Menu, Moon, Search, Sun, Wifi, WifiOff } from 'lucide-react'
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { healthApi } from '../../api/services'
import { useAuth } from '../../context/AuthContext'
import { useTheme } from '../../context/ThemeContext'
import { initials } from '../../utils/format'

export default function Topbar({ setMobileOpen }) {
  const { user, logout } = useAuth(); const { theme, toggleTheme } = useTheme(); const navigate = useNavigate()
  const [online, setOnline] = useState(null); const [menuOpen, setMenuOpen] = useState(false)
  useEffect(() => {
    let active = true
    const check = async () => { try { const data = await healthApi.public(); if (active) setOnline(data.status === 'UP') } catch { if (active) setOnline(false) } }
    check(); const id = setInterval(check, 30000); return () => { active = false; clearInterval(id) }
  }, [])
  const handleLogout = async () => { await logout(); navigate('/login', { replace: true }) }
  return <header className="sticky top-0 z-30 flex h-20 items-center justify-between border-b border-slate-200/70 bg-white/80 px-4 backdrop-blur-xl dark:border-slate-800 dark:bg-slate-950/80 sm:px-6 lg:px-8">
    <div className="flex items-center gap-3"><button className="rounded-xl p-2.5 text-slate-600 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800 lg:hidden" onClick={() => setMobileOpen(true)}><Menu /></button><div className="hidden items-center gap-3 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-2.5 dark:border-slate-800 dark:bg-slate-900 md:flex"><Search size={17} className="text-slate-400" /><span className="text-sm text-slate-400">Search records from each module</span><span className="rounded-lg bg-white px-2 py-1 text-[10px] font-bold text-slate-400 shadow-sm dark:bg-slate-800">CTRL K</span></div></div>
    <div className="flex items-center gap-2 sm:gap-3">
      <div className={`hidden items-center gap-2 rounded-full px-3 py-1.5 text-xs font-bold sm:flex ${online ? 'bg-emerald-50 text-emerald-700 dark:bg-emerald-500/10 dark:text-emerald-300' : 'bg-rose-50 text-rose-700 dark:bg-rose-500/10 dark:text-rose-300'}`}>{online ? <Wifi size={14} /> : <WifiOff size={14} />}{online === null ? 'Checking' : online ? 'Backend online' : 'Backend offline'}</div>
      <button className="topbar-button" onClick={toggleTheme} aria-label="Toggle theme">{theme === 'dark' ? <Sun size={19} /> : <Moon size={19} />}</button>
      <button className="topbar-button relative" aria-label="Notifications"><Bell size={19} /><span className="absolute right-2 top-2 h-2 w-2 rounded-full bg-orange-500 ring-2 ring-white dark:ring-slate-900" /></button>
      <div className="relative"><button onClick={() => setMenuOpen((v) => !v)} className="flex items-center gap-3 rounded-2xl p-1.5 transition hover:bg-slate-100 dark:hover:bg-slate-800"><div className="flex h-10 w-10 items-center justify-center rounded-xl bg-gradient-to-br from-blue-600 to-emerald-500 text-sm font-black text-white shadow-md">{initials(user?.fullName)}</div><div className="hidden text-left xl:block"><p className="max-w-40 truncate text-sm font-bold text-slate-800 dark:text-white">{user?.fullName}</p><p className="text-xs text-slate-400">{user?.roles?.[0]?.replace('_', ' ')}</p></div></button>
        {menuOpen && <><button className="fixed inset-0 z-40 cursor-default" onClick={() => setMenuOpen(false)} /><div className="absolute right-0 z-50 mt-2 w-64 rounded-2xl border border-slate-200 bg-white p-2 shadow-float dark:border-slate-800 dark:bg-slate-900"><div className="border-b border-slate-100 px-3 py-3 dark:border-slate-800"><p className="font-bold text-slate-900 dark:text-white">{user?.fullName}</p><p className="truncate text-xs text-slate-500">{user?.email}</p></div><button onClick={() => { setMenuOpen(false); navigate('/profile') }} className="mt-2 flex w-full items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-semibold text-slate-600 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800"><Settings2Icon /> Profile & security</button><button onClick={handleLogout} className="flex w-full items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-semibold text-rose-600 hover:bg-rose-50 dark:hover:bg-rose-500/10"><LogOut size={17} /> Sign out</button></div></>}
      </div>
    </div>
  </header>
}

function Settings2Icon() { return <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M12.22 2h-.44a2 2 0 0 0-2 2v.18a2 2 0 0 1-1 1.73l-.43.25a2 2 0 0 1-2 0l-.15-.08a2 2 0 0 0-2.73.73l-.22.38a2 2 0 0 0 .73 2.73l.15.1a2 2 0 0 1 1 1.72v.51a2 2 0 0 1-1 1.74l-.15.09a2 2 0 0 0-.73 2.73l.22.38a2 2 0 0 0 2.73.73l.15-.08a2 2 0 0 1 2 0l.43.25a2 2 0 0 1 1 1.73V20a2 2 0 0 0 2 2h.44a2 2 0 0 0 2-2v-.18a2 2 0 0 1 1-1.73l.43-.25a2 2 0 0 1 2 0l.15.08a2 2 0 0 0 2.73-.73l.22-.38a2 2 0 0 0-.73-2.73l-.15-.09a2 2 0 0 1-1-1.74v-.51a2 2 0 0 1 1-1.74l.15-.09a2 2 0 0 0 .73-2.73l-.22-.38a2 2 0 0 0-2.73-.73l-.15.08a2 2 0 0 1-2 0l-.43-.25a2 2 0 0 1-1-1.73V4a2 2 0 0 0-2-2Z"/><circle cx="12" cy="12" r="3"/></svg> }
