import { NavLink } from 'react-router'
import homeIcon from '../assets/icons/home.svg'
import messageIcon from '../assets/icons/message.svg'
import plusIcon from '../assets/icons/plus.svg'
import searchIcon from '../assets/icons/search.svg'
import userIcon from '../assets/icons/user.svg'
import { useAuth } from '../features/auth/AuthContext'
import { useUnreadMessages } from '../features/chat/unread'
import { Icon } from './ui/Icon'
import { UnreadBadge } from './ui/UnreadBadge'

const item =
  'flex flex-1 flex-col items-center justify-center gap-1 text-[11px] font-medium focus-visible:outline-2 focus-visible:-outline-offset-2 focus-visible:outline-brand-700'

/** Barra de navegação do celular (Figma: BottomNav). Na web, o cabeçalho cumpre esse papel. */
export function BottomNav() {
  const { session } = useAuth()
  const isProvider = session?.user.role === 'PROVIDER'
  const unread = useUnreadMessages()

  return (
    <nav
      aria-label="Navegação principal"
      className="fixed inset-x-0 bottom-0 z-20 flex h-[72px] border-t border-slate-200 bg-white pb-[env(safe-area-inset-bottom)] lg:hidden"
    >
      <NavLink
        to="/"
        end
        className={({ isActive }) => `${item} ${isActive ? 'text-brand-700' : 'text-slate-500'}`}
      >
        <Icon src={homeIcon} size={24} />
        Início
      </NavLink>
      <NavLink
        to="/buscar"
        className={({ isActive }) => `${item} ${isActive ? 'text-brand-700' : 'text-slate-500'}`}
      >
        <Icon src={searchIcon} size={24} />
        Buscar
      </NavLink>
      {isProvider && (
        <NavLink
          to="/publicar"
          className={({ isActive }) => `${item} ${isActive ? 'text-brand-700' : 'text-slate-500'}`}
        >
          <span className="bg-brand-700 -mt-5 flex size-11 items-center justify-center rounded-full text-white">
            <Icon src={plusIcon} size={24} />
          </span>
          Anunciar
        </NavLink>
      )}
      {session && (
        <NavLink
          to="/mensagens"
          className={({ isActive }) => `${item} ${isActive ? 'text-brand-700' : 'text-slate-500'}`}
        >
          <span className="relative">
            <Icon src={messageIcon} size={24} />
            <UnreadBadge count={unread} className="absolute -top-1.5 -right-2.5" />
          </span>
          Mensagens
        </NavLink>
      )}
      <NavLink
        to={session ? '/conta' : '/entrar'}
        className={({ isActive }) => `${item} ${isActive ? 'text-brand-700' : 'text-slate-500'}`}
      >
        <Icon src={userIcon} size={24} />
        Perfil
      </NavLink>
    </nav>
  )
}
