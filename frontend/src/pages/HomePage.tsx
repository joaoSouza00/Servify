import { useState } from 'react'
import { Link } from 'react-router'
import { useAuth } from '../features/auth/AuthContext'

/** Página inicial provisória. O feed (tela 01) entra na Sprint 2. */
export function HomePage() {
  const { status, session, signOut } = useAuth()
  const [signingOut, setSigningOut] = useState(false)

  async function handleSignOut() {
    setSigningOut(true)
    await signOut()
    setSigningOut(false)
  }

  return (
    <main className="flex min-h-svh flex-col items-center justify-center gap-4 p-6 text-center">
      <h1 className="text-brand-700 text-4xl font-bold">Servify</h1>

      {status === 'loading' && <p className="text-slate-500">Carregando…</p>}

      {status === 'authenticated' && session && (
        <>
          <p className="text-slate-600">
            Olá, <strong className="text-slate-900">{session.user.name}</strong>! Você entrou como{' '}
            {session.user.role === 'PROVIDER' ? 'prestador' : 'cliente'}.
          </p>
          <div className="flex gap-3">
            {session.user.role === 'PROVIDER' && (
              <Link
                to="/publicar"
                className="bg-brand-700 hover:bg-brand-800 rounded-xl px-5 py-2.5 font-medium text-white"
              >
                Nova publicação
              </Link>
            )}
            <Link
              to="/conta"
              className="border-brand-700 text-brand-700 hover:bg-brand-50 rounded-xl border px-5 py-2.5 font-medium"
            >
              Minha conta
            </Link>
          </div>
          <button
            type="button"
            onClick={handleSignOut}
            disabled={signingOut}
            className="text-brand-700 text-sm font-medium hover:underline disabled:opacity-60"
          >
            {signingOut ? 'Saindo…' : 'Sair'}
          </button>
        </>
      )}

      {status === 'anonymous' && (
        <>
          <p className="max-w-md text-slate-600">
            Portfólio e reputação para prestadores de serviço.
          </p>
          <div className="flex gap-3">
            <Link
              to="/entrar"
              className="border-brand-700 text-brand-700 hover:bg-brand-50 rounded-xl border px-5 py-2.5 font-medium"
            >
              Entrar
            </Link>
            <Link
              to="/cadastro"
              className="bg-brand-700 hover:bg-brand-800 rounded-xl px-5 py-2.5 font-medium text-white"
            >
              Criar conta
            </Link>
          </div>
        </>
      )}
    </main>
  )
}
