import starIcon from '../../../assets/icons/star.svg'
import { Icon } from '../../../components/ui/Icon'
import { ratingLabel, reviewCountLabel } from '../rating'

type RatingSummaryProps = {
  average: number
  count: number
}

/** Nota média e total de avaliações (RF09, RN17). */
export function RatingSummary({ average, count }: RatingSummaryProps) {
  return (
    <span className="flex items-center gap-1">
      <Icon src={starIcon} size={16} className="text-amber-400" />
      <span className="text-sm font-semibold text-slate-900">{ratingLabel(average, count)}</span>
      {count > 0 && <span className="text-xs text-slate-500">({reviewCountLabel(count)})</span>}
    </span>
  )
}
