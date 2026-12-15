import { Icon } from '../../../components/ui/Icon'

type EmptyStateProps = {
  icon: string
  title: string
  description: string
}

export function EmptyState({ icon, title, description }: EmptyStateProps) {
  return (
    <div className="flex flex-col items-center px-6 py-10 text-center">
      <span className="flex size-[72px] items-center justify-center rounded-full bg-slate-100 text-slate-500">
        <Icon src={icon} size={28} />
      </span>
      <p className="mt-4 text-base font-semibold text-slate-900">{title}</p>
      <p className="mt-1 max-w-xs text-sm text-slate-500">{description}</p>
    </div>
  )
}
