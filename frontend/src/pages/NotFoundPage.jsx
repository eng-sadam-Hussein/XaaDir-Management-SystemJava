import { ArrowLeft } from 'lucide-react'
import { Link } from 'react-router-dom'
import Button from '../components/ui/Button'
export default function NotFoundPage(){return <div className="flex min-h-[70vh] items-center justify-center"><div className="text-center"><p className="text-8xl font-black text-blue-600">404</p><h1 className="mt-4 text-2xl font-extrabold text-slate-900 dark:text-white">Page not found</h1><p className="mt-2 text-slate-500">The requested XaaDir workspace does not exist.</p><Link to="/"><Button className="mt-6"><ArrowLeft size={18}/> Back to dashboard</Button></Link></div></div>}
