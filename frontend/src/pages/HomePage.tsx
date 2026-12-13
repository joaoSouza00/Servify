import { Link } from 'react-router'
import { useAuth } from '../features/auth/AuthContext'

/** Página inicial provisória. O feed (tela 01) entra na Sprint 2. */
export function HomePage() {
  const { session, signOut } = useAuth()

  return (
    <main className="flex min-h-svh flex-col items-center justify-center gap-4 p-6 text-center">
      <h1 className="text-brand-700 text-4xl font-bold">Servify</h1>

      {session ? (
        <>
          <p className="text-slate-600">
            Olá, <strong className="text-slate-900">{session.user.name}</strong>! Sua conta de{' '}
            {session.user.role === 'PROVIDER' ? 'prestador' : 'cliente'} foi criada.
          </p>
          <button
            type="button"
            onClick={signOut}
            className="text-brand-700 text-sm font-medium hover:underline"
          >
            Sair
          </button>
        </>
      ) : (
        <>
          <p className="max-w-md text-slate-600">
            Portfólio e reputação para prestadores de serviço.
          </p>
          <Link
            to="/cadastro"
            className="bg-brand-700 hover:bg-brand-800 rounded-xl px-5 py-2.5 font-medium text-white"
          >
            Criar conta
          </Link>
        </>
      )}
    </main>
  )
}
