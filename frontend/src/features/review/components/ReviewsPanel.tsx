import { useNavigate } from 'react-router'
import pencilIcon from '../../../assets/icons/pencil.svg'
import starIcon from '../../../assets/icons/star.svg'
import { Icon } from '../../../components/ui/Icon'
import { useAuth } from '../../auth/AuthContext'
import { EmptyState } from '../../provider/components/EmptyState'
import { ratingLabel, reviewCountLabel } from '../../provider/rating'
import { Stars } from './Stars'

type ReviewsPanelProps = {
  slug: string
  ratingAvg: number
  ratingCount: number
}

/** Aba Avaliações do perfil (tela 15). A lista e a distribuição por estrelas chegam na US11. */
export function ReviewsPanel({ slug, ratingAvg, ratingCount }: ReviewsPanelProps) {
  const navigate = useNavigate()
  const { session, status } = useAuth()
  const reviewPath = `/p/${slug}/avaliar`
  // Prestador não avalia (RN13); para quem não entrou, o login volta direto para cá.
  const canReview = status === 'anonymous' || session?.user.role === 'CLIENT'

  return (
    <div className="flex flex-col gap-4">
      {ratingCount > 0 && (
        <div className="flex items-center gap-4 rounded-2xl border border-slate-200 bg-white p-4">
          <span className="text-5xl font-bold text-slate-900">
            {ratingLabel(ratingAvg, ratingCount)}
          </span>
          <span className="flex flex-col gap-1">
            <Stars value={ratingAvg} />
            <span className="text-sm text-slate-500">{reviewCountLabel(ratingCount)}</span>
          </span>
        </div>
      )}

      {canReview && (
        <button
          type="button"
          onClick={() =>
            session ? navigate(reviewPath) : navigate('/entrar', { state: { from: reviewPath } })
          }
          className="border-brand-700 text-brand-700 hover:bg-brand-50 flex h-12 items-center justify-center gap-2 rounded-xl border text-sm font-semibold"
        >
          <Icon src={pencilIcon} size={18} />
          Avaliar este profissional
        </button>
      )}

      {ratingCount === 0 && (
        <EmptyState
          icon={starIcon}
          title="Ainda sem avaliações"
          description="Já contratou este profissional? Conte como foi e ajude outras pessoas."
        />
      )}
    </div>
  )
}
