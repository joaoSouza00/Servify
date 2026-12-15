import { Link } from 'react-router'
import { useAuth } from '../features/auth/AuthContext'
import { Logo } from './ui/Logo'

/** Cabeçalho das páginas públicas na web (tela 22). No celular não aparece. */
export function PublicHeader() {
  const { status } = useAuth()

  return (
    <header className="hidden border-b border-slate-200 bg-white lg:block">
      <div className="mx-auto flex h-[72px] max-w-[1200px] items-center justify-between px-6">
        <Link to="/" aria-label="Servify, página inicial">
          <Logo />
        </Link>
        {status === 'authenticated' && (
          <Link
            to="/conta"
            className="border-brand-700 text-brand-700 hover:bg-brand-50 rounded-xl border px-4 py-2.5 text-sm font-semibold"
          >
            Minha conta
          </Link>
        )}
        {status === 'anonymous' && (
          <nav aria-label="Acesso" className="flex items-center gap-3">
            <Link
              to="/entrar"
              className="rounded-xl px-4 py-2.5 text-sm font-semibold text-slate-900 hover:bg-slate-100"
            >
              Entrar
            </Link>
            <Link
              to="/cadastro"
              className="bg-brand-700 hover:bg-brand-800 rounded-xl px-4 py-2.5 text-sm font-semibold text-white"
            >
              Criar conta
            </Link>
          </nav>
        )}
      </div>
    </header>
  )
}
