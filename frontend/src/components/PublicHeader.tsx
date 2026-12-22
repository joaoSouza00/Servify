import { Link, useNavigate } from 'react-router'
import messageIcon from '../assets/icons/message.svg'
import searchIcon from '../assets/icons/search.svg'
import { useAuth } from '../features/auth/AuthContext'
import { useUnreadMessages } from '../features/chat/unread'
import { Icon } from './ui/Icon'
import { Logo } from './ui/Logo'
import { UnreadBadge } from './ui/UnreadBadge'

/** Cabeçalho das páginas públicas na web (tela 22). No celular não aparece. */
export function PublicHeader() {
  const { status } = useAuth()
  const navigate = useNavigate()
  const unread = useUnreadMessages()

  return (
    <header className="hidden border-b border-slate-200 bg-white lg:block">
      <div className="mx-auto flex h-[72px] max-w-[1200px] items-center justify-between px-6">
        <Link to="/" aria-label="Servify, página inicial">
          <Logo />
        </Link>
        <form
          role="search"
          onSubmit={(event) => {
            event.preventDefault()
            const q = new FormData(event.currentTarget).get('q')?.toString().trim()
            navigate(q ? `/buscar?q=${encodeURIComponent(q)}` : '/buscar')
          }}
          className="mx-8 max-w-md flex-1"
        >
          <label className="focus-within:border-brand-700 flex h-11 items-center gap-2 rounded-full border border-slate-200 bg-slate-50 px-4 text-slate-500">
            <Icon src={searchIcon} size={18} />
            <span className="sr-only">Buscar profissionais</span>
            <input
              name="q"
              type="search"
              placeholder="Buscar profissionais, serviços…"
              className="min-w-0 flex-1 bg-transparent text-sm text-slate-900 outline-none placeholder:text-slate-500"
            />
          </label>
        </form>
        {status === 'authenticated' && (
          <nav aria-label="Conta" className="flex items-center gap-2">
            <Link
              to="/mensagens"
              className="relative flex items-center gap-2 rounded-xl px-4 py-2.5 text-sm font-semibold text-slate-900 hover:bg-slate-100"
            >
              <span className="relative">
                <Icon src={messageIcon} size={20} />
                <UnreadBadge count={unread} className="absolute -top-2 -right-2.5" />
              </span>
              Mensagens
            </Link>
            <Link
              to="/conta"
              className="border-brand-700 text-brand-700 hover:bg-brand-50 rounded-xl border px-4 py-2.5 text-sm font-semibold"
            >
              Minha conta
            </Link>
          </nav>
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
