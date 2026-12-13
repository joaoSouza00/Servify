import { Link } from 'react-router'
import chevronRightIcon from '../../assets/icons/chevron-right.svg'
import { Icon } from './Icon'

type MenuRowProps = {
  to: string
  icon: string
  label: string
}

/** Linha de menu com ícone e seta (Figma: Row). */
export function MenuRow({ to, icon, label }: MenuRowProps) {
  return (
    <Link
      to={to}
      className="focus-visible:outline-brand-700 flex items-center gap-3 border-b border-slate-200 p-4 text-slate-700 last:border-b-0 hover:bg-slate-50 focus-visible:outline-2 focus-visible:-outline-offset-2"
    >
      <Icon src={icon} size={20} />
      <span className="flex-1 text-sm text-slate-900">{label}</span>
      <Icon src={chevronRightIcon} size={18} className="text-slate-500" />
    </Link>
  )
}
