import { Link } from 'react-router'

/** Rotas que ainda não existem (ex.: recuperar senha, que chega na Sprint 5). */
export function NotFoundPage() {
  return (
    <main className="flex min-h-svh flex-col items-center justify-center gap-3 p-6 text-center">
      <h1 className="text-xl font-semibold text-slate-900">Página não encontrada</h1>
      <p className="max-w-sm text-sm text-slate-500">
        Esta página não existe ou ainda está em construção.
      </p>
      <Link to="/" className="text-brand-700 text-sm font-semibold hover:underline">
        Voltar ao início
      </Link>
    </main>
  )
}
