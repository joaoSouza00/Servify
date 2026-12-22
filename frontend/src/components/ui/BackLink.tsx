import backIcon from '../../assets/icons/back.svg'
import { Icon } from './Icon'

type BackLinkProps = {
  onClick: () => void
  className?: string
}

/** "Voltar" da versão web. No celular o botão fica sobre a imagem do topo. */
export function BackLink({ onClick, className = '' }: BackLinkProps) {
  return (
    <button
      type="button"
      onClick={onClick}
      className={`focus-visible:outline-brand-700 hidden w-fit items-center gap-1.5 rounded-lg py-1 pr-2 text-sm font-medium text-slate-600 hover:text-slate-900 focus-visible:outline-2 lg:flex ${className}`}
    >
      <Icon src={backIcon} size={20} />
      Voltar
    </button>
  )
}
