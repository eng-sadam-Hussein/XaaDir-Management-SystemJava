import { ArrowRight, CheckCircle2, Eye, EyeOff, LockKeyhole, Mail, ShieldCheck, Sparkles, Wifi, WifiOff } from 'lucide-react'
import { useEffect, useState } from 'react'
import { useForm } from 'react-hook-form'
import toast from 'react-hot-toast'
import { Navigate, useLocation, useNavigate } from 'react-router-dom'
import logo from '../assets/xaadir-logo.png'
import { healthApi } from '../api/services'
import Button from '../components/ui/Button'
import FormField from '../components/ui/FormField'
import Input from '../components/ui/Input'
import { useAuth } from '../context/AuthContext'

export default function LoginPage() {
  const { login, isAuthenticated } = useAuth(); const navigate = useNavigate(); const location = useLocation()
  const [showPassword, setShowPassword] = useState(false); const [online, setOnline] = useState(null)
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm({ defaultValues: { login: '', password: '', remember: true } })
  useEffect(() => { healthApi.public().then((data) => setOnline(data.status === 'UP')).catch(() => setOnline(false)) }, [])
  if (isAuthenticated) return <Navigate to="/" replace />
  const onSubmit = async ({ login: identifier, password, remember }) => {
    try {
      await login({ login: identifier.trim(), password }, remember)
      toast.success('Welcome back to XaaDir')
      navigate(location.state?.from?.pathname || '/', { replace: true })
    } catch (error) { toast.error(error.friendlyMessage || 'Invalid username or password') }
  }
  return <main className="relative min-h-screen overflow-hidden bg-[#f6f9ff] px-4 py-8 dark:bg-slate-950 sm:px-6 lg:px-8">
    <div className="pointer-events-none absolute -left-32 -top-32 h-96 w-96 rounded-full bg-blue-500/15 blur-3xl" />
    <div className="pointer-events-none absolute -bottom-36 -right-20 h-[30rem] w-[30rem] rounded-full bg-emerald-500/15 blur-3xl" />
    <div className="pointer-events-none absolute right-[18%] top-[12%] h-52 w-52 rounded-full bg-orange-400/10 blur-3xl" />
    <div className="relative mx-auto grid min-h-[calc(100vh-4rem)] max-w-6xl items-center gap-10 lg:grid-cols-[1.05fr_.95fr]">
      <section className="hidden lg:block">
        <div className="inline-flex items-center gap-2 rounded-full border border-blue-100 bg-white/80 px-4 py-2 text-sm font-bold text-blue-700 shadow-sm backdrop-blur dark:border-blue-500/20 dark:bg-slate-900/70 dark:text-blue-300"><Sparkles size={16} /> Smart attendance. Clear decisions.</div>
        <h1 className="mt-8 max-w-2xl text-5xl font-black leading-[1.08] tracking-tight text-slate-950 dark:text-white xl:text-6xl">Manage every school day with <span className="bg-gradient-to-r from-blue-600 via-blue-500 to-emerald-500 bg-clip-text text-transparent">confidence.</span></h1>
        <p className="mt-6 max-w-xl text-lg leading-8 text-slate-600 dark:text-slate-300">XaaDir brings users, academic setup, enrollment, teaching assignments, attendance and reports into one secure workspace.</p>
        <div className="mt-10 grid max-w-xl grid-cols-2 gap-4">
          {[['Secure access', 'Role-based JWT protection'], ['Live reporting', 'Actionable attendance insight'], ['Real database', 'PostgreSQL-backed records'], ['Responsive UI', 'Designed for every device']].map(([title, text]) => <div key={title} className="rounded-2xl border border-white/70 bg-white/65 p-4 shadow-sm backdrop-blur dark:border-slate-800 dark:bg-slate-900/60"><CheckCircle2 className="text-emerald-500" size={21} /><p className="mt-3 font-bold text-slate-900 dark:text-white">{title}</p><p className="mt-1 text-sm text-slate-500">{text}</p></div>)}
        </div>
      </section>
      <section className="mx-auto w-full max-w-md">
        <div className="rounded-[2rem] border border-white/80 bg-white/90 p-6 shadow-[0_30px_100px_rgba(15,23,42,0.16)] backdrop-blur-xl dark:border-slate-800 dark:bg-slate-900/90 sm:p-8">
          <div className="flex items-start justify-between"><div className="flex h-20 w-24 items-center justify-center overflow-hidden rounded-2xl border border-slate-100 bg-white p-1 shadow-sm"><img src={logo} alt="XaaDir Attendance System" className="h-full w-full object-contain" /></div><div className={`inline-flex items-center gap-2 rounded-full px-3 py-1.5 text-xs font-bold ${online ? 'bg-emerald-50 text-emerald-700 dark:bg-emerald-500/10 dark:text-emerald-300' : 'bg-rose-50 text-rose-700 dark:bg-rose-500/10 dark:text-rose-300'}`}>{online ? <Wifi size={14} /> : <WifiOff size={14} />}{online === null ? 'Checking API' : online ? 'System online' : 'API offline'}</div></div>
          <div className="mt-8"><p className="text-xs font-black uppercase tracking-[0.22em] text-blue-600">Secure sign in</p><h2 className="mt-2 text-3xl font-black tracking-tight text-slate-950 dark:text-white">Welcome back</h2><p className="mt-2 text-sm leading-6 text-slate-500">Enter your administrator, academic officer or teacher account.</p></div>
          <form onSubmit={handleSubmit(onSubmit)} className="mt-8 space-y-5">
            <FormField label="Username or email" required error={errors.login?.message}><Input icon={Mail} autoComplete="username" placeholder="admin or admin@xaadir.com" {...register('login', { required: 'Username or email is required' })} /></FormField>
            <FormField label="Password" required error={errors.password?.message}><div className="relative"><Input icon={LockKeyhole} type={showPassword ? 'text' : 'password'} autoComplete="current-password" placeholder="Enter your password" className="pr-12" {...register('password', { required: 'Password is required' })} /><button type="button" onClick={() => setShowPassword((v) => !v)} className="absolute right-3.5 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-700 dark:hover:text-white">{showPassword ? <EyeOff size={18} /> : <Eye size={18} />}</button></div></FormField>
            <div className="flex items-center justify-between"><label className="flex cursor-pointer items-center gap-2 text-sm font-medium text-slate-600 dark:text-slate-300"><input type="checkbox" className="h-4 w-4 rounded border-slate-300 text-blue-600 focus:ring-blue-500" {...register('remember')} /> Keep me signed in</label><span className="text-xs font-semibold text-slate-400">Contact your admin to reset</span></div>
            <Button type="submit" size="lg" loading={isSubmitting} className="w-full">Sign in to workspace <ArrowRight size={18} /></Button>
          </form>
          <div className="mt-6 flex items-center justify-center gap-2 rounded-2xl bg-slate-50 px-4 py-3 text-xs font-medium text-slate-500 dark:bg-slate-800/70"><ShieldCheck size={16} className="text-emerald-500" /> Encrypted access through Spring Security and JWT</div>
        </div>
        <p className="mt-6 text-center text-xs text-slate-400">XaaDir Attendance Management System · Professional Edition</p>
      </section>
    </div>
  </main>
}
