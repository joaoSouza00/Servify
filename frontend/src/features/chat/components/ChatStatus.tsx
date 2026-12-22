import { Link } from 'react-router'
import { TopBar } from '../../../components/ui/TopBar'

/** Conversa não encontrada ou erro ao carregar. */
export function ChatStatus({ title, description }: { title: string; description: string }) {
  return (
    <>
      <TopBar title="Mensagens" backTo="/mensagens" />
      <div className="flex flex-1 flex-col items-center justify-center gap-3 p-6 text-center">
        <h2 className="text-lg font-semibold text-slate-900">{title}</h2>
        <p className="max-w-sm text-sm text-slate-500">{description}</p>
        <Link to="/mensagens" className="text-brand-700 text-sm font-semibold hover:underline">
          Ver minhas conversas
        </Link>
      </div>
    </>
  )
}
