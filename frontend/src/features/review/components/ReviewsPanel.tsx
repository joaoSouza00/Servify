import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router'
import pencilIcon from '../../../assets/icons/pencil.svg'
import starIcon from '../../../assets/icons/star.svg'
import { Icon } from '../../../components/ui/Icon'
import { errorMessage } from '../../../lib/api'
import { useAuth } from '../../auth/AuthContext'
import { EmptyState } from '../../provider/components/EmptyState'
import { getMyReview, getRatingSummary, getReviews } from '../api'
import type { RatingSummary, Review } from '../types'
import { RatingOverview } from './RatingOverview'
import { ReviewCard } from './ReviewCard'

type ReviewsState = {
  summary: RatingSummary | null
  reviews: Review[]
  nextPage: number | null
  loading: boolean
  error: string | null
}

/** Aba Avaliações do perfil (tela 15, US11). */
export function ReviewsPanel({ slug }: { slug: string }) {
  const navigate = useNavigate()
  const { session, status, request } = useAuth()
  const [mine, setMine] = useState<Review | null>(null)
  const [state, setState] = useState<ReviewsState>({
    summary: null,
    reviews: [],
    nextPage: null,
    loading: true,
    error: null,
  })
  const reviewPath = `/p/${slug}/avaliar`
  // Prestador não avalia (RN13); quem não entrou faz login e volta direto para a avaliação.
  const isClient = session?.user.role === 'CLIENT'
  const canReview = status === 'anonymous' || isClient

  useEffect(() => {
    if (!isClient) return
    let active = true
    getMyReview(request, slug)
      .then((review) => active && setMine(review))
      .catch(() => {
        // Sem essa informação o botão só fica como "Avaliar"; a tela de avaliação confere de novo.
      })
    return () => {
      active = false
    }
  }, [isClient, request, slug])

  useEffect(() => {
    let active = true
    Promise.all([getRatingSummary(slug), getReviews(slug, 0)])
      .then(([summary, page]) => {
        if (!active) return
        setState({
          summary,
          reviews: page.content,
          nextPage: page.last ? null : page.page + 1,
          loading: false,
          error: null,
        })
      })
      .catch((error) => {
        if (!active) return
        setState((s) => ({
          ...s,
          loading: false,
          error: errorMessage(error, 'Não foi possível carregar as avaliações.'),
        }))
      })
    return () => {
      active = false
    }
  }, [slug])

  async function loadMore() {
    if (state.nextPage === null) return
    setState((s) => ({ ...s, loading: true, error: null }))
    try {
      const page = await getReviews(slug, state.nextPage)
      setState((s) => ({
        ...s,
        reviews: [...s.reviews, ...page.content],
        nextPage: page.last ? null : page.page + 1,
        loading: false,
      }))
    } catch (error) {
      setState((s) => ({
        ...s,
        loading: false,
        error: errorMessage(error, 'Não foi possível carregar mais avaliações.'),
      }))
    }
  }

  const { summary, reviews } = state
  const isEmpty = summary !== null && summary.ratingCount === 0

  return (
    <div className="flex flex-col gap-4">
      {summary && summary.ratingCount > 0 && <RatingOverview summary={summary} />}

      {canReview && (
        <button
          type="button"
          onClick={() =>
            session ? navigate(reviewPath) : navigate('/entrar', { state: { from: reviewPath } })
          }
          className="border-brand-700 text-brand-700 hover:bg-brand-50 flex h-12 items-center justify-center gap-2 rounded-xl border text-sm font-semibold"
        >
          <Icon src={pencilIcon} size={18} />
          {mine ? 'Editar minha avaliação' : 'Avaliar este profissional'}
        </button>
      )}

      {isEmpty && (
        <EmptyState
          icon={starIcon}
          title="Ainda sem avaliações"
          description="Já contratou este profissional? Conte como foi e ajude outras pessoas."
        />
      )}

      {reviews.length > 0 && (
        <ul className="flex flex-col gap-3">
          {reviews.map((review) => (
            <li key={review.id}>
              <ReviewCard review={review} mine={review.id === mine?.id} />
            </li>
          ))}
        </ul>
      )}

      {state.loading && (
        <p className="text-center text-sm text-slate-500" aria-live="polite">
          Carregando avaliações…
        </p>
      )}
      {state.error && (
        <p role="alert" className="text-center text-sm text-red-600">
          {state.error}
        </p>
      )}
      {!state.loading && state.nextPage !== null && (
        <button
          type="button"
          onClick={loadMore}
          className="text-brand-700 hover:bg-brand-50 mx-auto flex h-10 items-center rounded-xl px-5 text-sm font-semibold"
        >
          Ver mais avaliações
        </button>
      )}
    </div>
  )
}
