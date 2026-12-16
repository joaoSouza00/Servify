import { Link } from 'react-router'

type StatusMessageProps = {
  title: string
  description: string
  onRetry?: () => void
}

/** Página não encontrada ou falha ao carregar, com opção de tentar de novo. */
export function StatusMessage({ title, description, onRetry }: StatusMessageProps) {
  return (
    <main className="flex flex-1 flex-col items-center justify-center gap-3 p-6 text-center">
      <h1 className="text-xl font-semibold text-slate-900">{title}</h1>
      <p className="max-w-sm text-sm text-slate-500">{description}</p>
      {onRetry && (
        <button
          type="button"
          onClick={onRetry}
          className="bg-brand-700 hover:bg-brand-800 rounded-xl px-5 py-2.5 text-sm font-semibold text-white"
        >
          Tentar novamente
        </button>
      )}
      <Link to="/" className="text-brand-700 text-sm font-semibold hover:underline">
        Voltar ao início
      </Link>
    </main>
  )
}
