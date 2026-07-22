import logo from '../../assets/xaadir-logo.png'
export default function LoadingScreen({ label = 'Loading XaaDir...' }) {
  return <div className="flex min-h-screen items-center justify-center bg-slate-50 dark:bg-slate-950"><div className="text-center"><div className="mx-auto flex h-20 w-20 items-center justify-center overflow-hidden rounded-3xl bg-white p-2 shadow-card dark:bg-slate-900"><img src={logo} className="h-full w-full object-contain" /></div><div className="mx-auto mt-6 h-1.5 w-44 overflow-hidden rounded-full bg-slate-200 dark:bg-slate-800"><div className="h-full w-2/3 animate-pulse rounded-full bg-gradient-to-r from-blue-600 via-emerald-500 to-orange-500" /></div><p className="mt-3 text-sm font-medium text-slate-500">{label}</p></div></div>
}
