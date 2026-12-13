import type { InputHTMLAttributes, Ref } from 'react'
import { Icon } from '../../../components/ui/Icon'

type AccountTypeCardProps = Omit<InputHTMLAttributes<HTMLInputElement>, 'type'> & {
  icon: string
  title: string
  description: string
  ref?: Ref<HTMLInputElement>
}

/**
 * Opção de tipo de conta (Figma: TypeCard). É um radio nativo estilizado:
 * funciona com teclado (setas) e leitor de tela sem código extra.
 */
export function AccountTypeCard({ icon, title, description, ref, ...props }: AccountTypeCardProps) {
  return (
    <label className="group has-checked:border-brand-700 has-checked:bg-brand-50 has-focus-visible:outline-brand-700 flex flex-1 cursor-pointer flex-col gap-2 rounded-2xl border border-slate-200 bg-white p-3 transition-colors hover:border-slate-300 has-checked:border-2 has-checked:p-[11px] has-focus-visible:outline-2 has-focus-visible:outline-offset-2">
      <input ref={ref} type="radio" className="sr-only" {...props} />
      <span className="group-has-checked:bg-brand-700 flex size-10 items-center justify-center rounded-full bg-slate-100 text-slate-700 group-has-checked:text-white">
        <Icon src={icon} size={18} />
      </span>
      <span className="group-has-checked:text-brand-700 text-sm font-semibold text-slate-900">
        {title}
      </span>
      <span className="text-xs text-slate-500">{description}</span>
    </label>
  )
}
