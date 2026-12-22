import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import starIcon from '../../../assets/icons/star.svg'
import { Alert } from '../../../components/ui/Alert'
import { Avatar } from '../../../components/ui/Avatar'
import { TopBar } from '../../../components/ui/TopBar'
import { errorMessage } from '../../../lib/api'
import { formatRelative } from '../../../lib/format'
import { useAuth } from '../../auth/AuthContext'
import { EmptyState } from '../../provider/components/EmptyState'
import { Stars } from '../../review/components/Stars'
import { getMyReviews } from '../api'
import type { MyReview } from '../types'

type State = {
  reviews: MyReview[]
  nextPage: number | null
  loading: boolean
  error: string | null
}

/** Minha conta · Minhas avaliações (tela 17). */
export function MyReviewsPage() {
  const { request } = useAuth()
  const [state, setState] = useState<State>({
    reviews: [],
    nextPage: null,
    loading: true,
    error: null,
  })

  async function load(page: number) {
    setState((s) => ({ ...s, loading: true, error: null }))
    try {
      const result = await getMyReviews(request, page)
      setState((s) => ({
        reviews: page === 0 ? result.content : [...s.reviews, ...result.content],
        nextPage: result.last ? null : result.page + 1,
        loading: false,
        error: null,
      }))
    } catch (error) {
      setState((s) => ({
        ...s,
        loading: false,
        error: errorMessage(error, 'Não foi possível carregar suas avaliações.'),
      }))
    }
  }

  useEffect(() => {
    let active = true
    getMyReviews(request, 0)
      .then((result) => {
        if (!active) return
        setState({
          reviews: result.content,
          nextPage: result.last ? null : result.page + 1,
          loading: false,
          error: null,
        })
      })
      .catch((error) => {
        if (active)
          setState((s) => ({
            ...s,
            loading: false,
            error: errorMessage(error, 'Não foi possível carregar suas avaliações.'),
          }))
      })
    return () => {
      active = false
    }
  }, [request])

  const empty = !state.loading && !state.error && state.reviews.length === 0

  return (
    <>
      <TopBar title="Minhas avaliações" backTo="/conta" />
      <div className="flex flex-1 flex-col gap-3 bg-slate-50 px-4 pt-4 pb-6 sm:rounded-b-3xl">
        {state.error && <Alert tone="error">{state.error}</Alert>}
        {empty && (
          <EmptyState
            icon={starIcon}
            title="Você ainda não avaliou ninguém"
            description="Depois de contratar um profissional, avalie pelo perfil dele."
          />
        )}

        <ul className="flex flex-col gap-3">
          {state.reviews.map((review) => (
            <li key={review.id} className="rounded-2xl border border-slate-200 bg-white p-4">
              <div className="flex items-center gap-3">
                <Link
                  to={`/p/${review.provider.slug}`}
                  className="flex min-w-0 flex-1 items-center gap-3"
                >
                  <Avatar src={review.provider.avatarUrl} name={review.provider.professionalName} />
                  <span className="flex min-w-0 flex-col gap-0.5">
                    <span className="truncate text-sm font-semibold text-slate-900">
                      {review.provider.professionalName}
                    </span>
                    <Stars value={review.rating} size={14} />
                  </span>
                </Link>
                <span className="shrink-0 text-xs text-slate-500">
                  {formatRelative(review.createdAt)}
                </span>
              </div>
              {review.comment && (
                <p className="mt-3 text-sm whitespace-pre-line text-slate-700">{review.comment}</p>
              )}
              <Link
                to={`/p/${review.provider.slug}/avaliar`}
                className="text-brand-700 mt-3 inline-block text-sm font-semibold hover:underline"
              >
                Editar avaliação
              </Link>
            </li>
          ))}
        </ul>

        {state.loading && <p className="text-center text-sm text-slate-500">Carregando…</p>}
        {!state.loading && state.nextPage !== null && (
          <button
            type="button"
            onClick={() => void load(state.nextPage ?? 0)}
            className="text-brand-700 hover:bg-brand-50 mx-auto flex h-10 items-center rounded-xl px-5 text-sm font-semibold"
          >
            Ver mais
          </button>
        )}
      </div>
    </>
  )
}
