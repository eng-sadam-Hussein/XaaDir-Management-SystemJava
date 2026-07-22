import { useState } from 'react'
import { Outlet } from 'react-router-dom'
import Sidebar from './Sidebar'
import Topbar from './Topbar'
import { cx } from '../../utils/format'
export default function AppShell() {
  const [collapsed, setCollapsed] = useState(false); const [mobileOpen, setMobileOpen] = useState(false)
  return <div className="min-h-screen bg-slate-50 dark:bg-slate-950"><Sidebar {...{ collapsed, setCollapsed, mobileOpen, setMobileOpen }} /><div className={cx('min-h-screen transition-all duration-300', collapsed ? 'lg:pl-24' : 'lg:pl-72')}><Topbar setMobileOpen={setMobileOpen} /><main className="mx-auto max-w-[1600px] p-4 sm:p-6 lg:p-8"><Outlet /></main></div></div>
}
