import { useNavigate } from 'react-router'
import backIcon from '../../assets/icons/back.svg'
import { Icon } from './Icon'

type TopBarProps = {
  title: string
  /** Rota de volta. Sem ela, volta para a página anterior do histórico. */
  backTo?: string
}

/** Barra superior com voltar e título (Figma: TopBar). */
export function TopBar({ title, backTo }: TopBarProps) {
  const navigate = useNavigate()

  return (
    <header className="flex h-14 items-center gap-3 px-4 py-3">
      <button
        type="button"
        onClick={() => (backTo ? navigate(backTo) : navigate(-1))}
        aria-label="Voltar"
        className="focus-visible:outline-brand-700 -m-2 rounded-full p-2 text-slate-700 hover:bg-slate-100 focus-visible:outline-2"
      >
        <Icon src={backIcon} size={24} />
      </button>
      <h1 className="flex-1 text-lg font-semibold text-slate-900">{title}</h1>
    </header>
  )
}
