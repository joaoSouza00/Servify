import { useState } from 'react'
import { Link, useLocation } from 'react-router'
import briefcaseIcon from '../../../assets/icons/briefcase.svg'
import imagePlusIcon from '../../../assets/icons/image-plus.svg'
import lockIcon from '../../../assets/icons/lock.svg'
import logOutIcon from '../../../assets/icons/log-out.svg'
import starIcon from '../../../assets/icons/star.svg'
import trashIcon from '../../../assets/icons/trash.svg'
import userIcon from '../../../assets/icons/user-field.svg'
import profileIcon from '../../../assets/icons/user.svg'
import { BottomNav } from '../../../components/BottomNav'
import { Alert } from '../../../components/ui/Alert'
import { Icon } from '../../../components/ui/Icon'
import { MenuRow } from '../../../components/ui/MenuRow'
import { TopBar } from '../../../components/ui/TopBar'
import { useAuth } from '../../auth/AuthContext'

/** Tela 17 · Minha conta (US04). */
export function AccountPage() {
  const { session, signOut } = useAuth()
  const location = useLocation()
  const [signingOut, setSigningOut] = useState(false)
  const message = (location.state as { message?: string } | null)?.message

  if (!session) return null
  const { user } = session
  const isProvider = user.role === 'PROVIDER'

  async function handleSignOut() {
    setSigningOut(true)
    await signOut()
  }

  return (
    <>
      <TopBar title="Minha conta" backTo="/" />

      <div className="flex flex-1 flex-col gap-4 bg-slate-50 px-4 pt-4 pb-24 sm:rounded-b-3xl lg:pb-6">
        {message && <Alert tone="success">{message}</Alert>}

        <section className="flex items-center gap-3 rounded-2xl border border-slate-200 bg-white p-4">
          <span className="flex size-14 shrink-0 items-center justify-center rounded-full bg-slate-200 text-slate-500">
            <Icon src={userIcon} size={25} />
          </span>
          <div className="flex min-w-0 flex-col items-start gap-0.5">
            <p className="truncate text-base leading-[22px] font-semibold text-slate-900">
              {user.name}
            </p>
            <p className="truncate text-xs text-slate-500">{user.email}</p>
            <span className="bg-brand-50 text-brand-700 rounded-full px-2 py-0.5 text-xs font-medium">
              {isProvider ? 'Prestador' : 'Cliente'}
            </span>
          </div>
        </section>

        <nav
          aria-label="Opções da conta"
          className="flex flex-col overflow-hidden rounded-2xl border border-slate-200 bg-white"
        >
          {isProvider && (
            <>
              <MenuRow to="/publicar" icon={imagePlusIcon} label="Nova publicação" />
              <MenuRow to="/meu-perfil" icon={profileIcon} label="Ver meu perfil público" />
              <MenuRow to="/perfil-profissional" icon={briefcaseIcon} label="Perfil profissional" />
            </>
          )}
          {!isProvider && (
            <MenuRow to="/conta/avaliacoes" icon={starIcon} label="Minhas avaliações" />
          )}
          <MenuRow to="/conta/dados" icon={userIcon} label="Editar dados" />
          <MenuRow to="/conta/senha" icon={lockIcon} label="Alterar senha" />
        </nav>

        <div className="overflow-hidden rounded-2xl border border-slate-200 bg-white">
          <button
            type="button"
            onClick={handleSignOut}
            disabled={signingOut}
            className="flex w-full items-center gap-3 p-4 text-red-600 hover:bg-red-50 disabled:opacity-60"
          >
            <Icon src={logOutIcon} size={20} />
            <span className="text-sm">{signingOut ? 'Saindo…' : 'Sair'}</span>
          </button>
        </div>

        <Link
          to="/conta/excluir"
          className="mx-auto flex items-center gap-2 rounded-lg px-3 py-2 text-sm text-red-600 hover:bg-red-50"
        >
          <Icon src={trashIcon} size={16} />
          Excluir conta
        </Link>
      </div>
      <BottomNav />
    </>
  )
}
