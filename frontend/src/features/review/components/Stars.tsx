import starIcon from '../../../assets/icons/star.svg'
import { Icon } from '../../../components/ui/Icon'

/** Nota em estrelas, só para leitura. */
export function Stars({ value, size = 16 }: { value: number; size?: number }) {
  const filled = Math.round(value)
  return (
    <span className="flex gap-0.5" role="img" aria-label={`${filled} de 5 estrelas`}>
      {[1, 2, 3, 4, 5].map((n) => (
        <Icon
          key={n}
          src={starIcon}
          size={size}
          className={n <= filled ? 'text-amber-400' : 'text-slate-200'}
        />
      ))}
    </span>
  )
}
