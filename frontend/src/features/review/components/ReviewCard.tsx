import { formatRelative } from '../../../lib/format'
import type { Review } from '../types'
import { Stars } from './Stars'

function initials(name: string) {
  return name
    .replace('.', '')
    .split(/\s+/)
    .slice(0, 2)
    .map((part) => part.charAt(0).toUpperCase())
    .join('')
}

// Diferença mínima para mostrar "editada": a criação já grava updated_at alguns milissegundos depois.
const EDIT_THRESHOLD_MS = 60_000

type ReviewCardProps = {
  review: Review
  mine?: boolean
}

/** Uma avaliação na lista (tela 15). Cliente não tem foto, então mostramos as iniciais. */
export function ReviewCard({ review, mine = false }: ReviewCardProps) {
  const edited =
    new Date(review.updatedAt).getTime() - new Date(review.createdAt).getTime() > EDIT_THRESHOLD_MS

  return (
    <article
      className={`rounded-2xl border bg-white p-4 ${mine ? 'border-brand-500' : 'border-slate-200'}`}
    >
      <header className="flex items-center gap-3">
        <span
          aria-hidden="true"
          className="bg-brand-50 text-brand-700 flex size-10 shrink-0 items-center justify-center rounded-full text-sm font-semibold"
        >
          {initials(review.authorName)}
        </span>
        <div className="flex min-w-0 flex-1 flex-col gap-0.5">
          <span className="flex items-center gap-2">
            <span className="truncate text-sm font-semibold text-slate-900">
              {review.authorName}
            </span>
            {mine && (
              <span className="bg-brand-50 text-brand-700 shrink-0 rounded-full px-2 py-0.5 text-[11px] font-medium">
                Sua avaliação
              </span>
            )}
          </span>
          <Stars value={review.rating} size={14} />
        </div>
        <time dateTime={review.createdAt} className="shrink-0 text-xs text-slate-500">
          {formatRelative(review.createdAt)}
          {edited && ' · editada'}
        </time>
      </header>
      {review.comment && (
        <p className="mt-3 text-sm leading-5 whitespace-pre-line text-slate-700">
          {review.comment}
        </p>
      )}
    </article>
  )
}
