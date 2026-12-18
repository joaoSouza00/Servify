import { ratingLabel, reviewCountLabel } from '../../provider/rating'
import type { RatingSummary } from '../types'
import { Stars } from './Stars'

/** Média, total e barras de 5 a 1 estrela (tela 15, RF18). */
export function RatingOverview({ summary }: { summary: RatingSummary }) {
  const { ratingAvg, ratingCount, distribution } = summary
  const largest = Math.max(1, ...distribution.map((row) => row.count))

  return (
    <div className="flex items-center gap-5 rounded-2xl border border-slate-200 bg-white p-4">
      <div className="flex shrink-0 flex-col items-center gap-1">
        <span className="text-5xl leading-none font-bold text-slate-900">
          {ratingLabel(ratingAvg, ratingCount)}
        </span>
        <Stars value={ratingAvg} size={14} />
        <span className="text-xs text-slate-500">{reviewCountLabel(ratingCount)}</span>
      </div>
      <ul className="flex flex-1 flex-col gap-1.5" aria-label="Distribuição das notas">
        {distribution.map((row) => (
          <li key={row.stars} className="flex items-center gap-2 text-xs text-slate-500">
            <span className="w-2 text-right">{row.stars}</span>
            <span className="h-1.5 flex-1 overflow-hidden rounded-full bg-slate-100">
              <span
                className="block h-full rounded-full bg-amber-400"
                style={{ width: `${(row.count / largest) * 100}%` }}
              />
            </span>
            <span className="w-6 text-right tabular-nums">{row.count}</span>
            <span className="sr-only">
              {row.count} {row.count === 1 ? 'avaliação' : 'avaliações'} com {row.stars}{' '}
              {row.stars === 1 ? 'estrela' : 'estrelas'}
            </span>
          </li>
        ))}
      </ul>
    </div>
  )
}
