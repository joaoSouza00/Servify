import { Icon } from './Icon'

type OverlayButtonProps = {
  icon: string
  label: string
  onClick: () => void
  className?: string
}

/** Botão redondo sobre imagens (voltar, compartilhar). */
export function OverlayButton({ icon, label, onClick, className = '' }: OverlayButtonProps) {
  return (
    <button
      type="button"
      onClick={onClick}
      aria-label={label}
      className={`focus-visible:outline-brand-700 flex size-10 items-center justify-center rounded-full bg-white text-slate-700 shadow-sm hover:bg-slate-50 focus-visible:outline-2 ${className}`}
    >
      <Icon src={icon} size={20} />
    </button>
  )
}
