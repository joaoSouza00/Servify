import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { Alert } from '../../../components/ui/Alert'
import { Avatar } from '../../../components/ui/Avatar'
import { Button } from '../../../components/ui/Button'
import { TextAreaField } from '../../../components/ui/TextAreaField'
import { TopBar } from '../../../components/ui/TopBar'
import { ApiError, errorMessage } from '../../../lib/api'
import { useAuth } from '../../auth/AuthContext'
import { getPublicProfile } from '../../provider/api'
import type { PublicProfile } from '../../provider/types'
import { createReview } from '../api'
import { StarRatingInput } from '../components/StarRatingInput'

const COMMENT_MAX = 500

/** Tela 16 · Avaliar serviço (US09). */
export function ReviewPage() {
  const { slug = '' } = useParams()
  const navigate = useNavigate()
  const { request } = useAuth()
  const [profile, setProfile] = useState<PublicProfile | null>(null)
  const [loadError, setLoadError] = useState<string | null>(null)
  const [rating, setRating] = useState(0)
  const [comment, setComment] = useState('')
  const [ratingError, setRatingError] = useState<string | null>(null)
  const [formError, setFormError] = useState<string | null>(null)
  const [alreadyReviewed, setAlreadyReviewed] = useState(false)
  const [sending, setSending] = useState(false)

  useEffect(() => {
    let active = true
    getPublicProfile(slug)
      .then((loaded) => active && setProfile(loaded))
      .catch((error) => {
        if (active) setLoadError(errorMessage(error, 'Não foi possível carregar o profissional.'))
      })
    return () => {
      active = false
    }
  }, [slug])

  async function submit(event: FormEvent) {
    event.preventDefault()
    setFormError(null)
    if (rating === 0) {
      setRatingError('Escolha uma nota de 1 a 5.')
      return
    }
    setSending(true)
    try {
      await createReview(request, slug, { rating, comment })
      navigate(`/p/${slug}`, {
        replace: true,
        state: { message: 'Avaliação enviada. Obrigado!', tab: 'reviews' },
      })
    } catch (error) {
      setSending(false)
      if (error instanceof ApiError && error.status === 409) {
        setAlreadyReviewed(true)
        return
      }
      setFormError(errorMessage(error, 'Não foi possível enviar a avaliação. Tente novamente.'))
    }
  }

  const place = profile && [profile.categoryName, profile.city].filter(Boolean).join(' · ')

  return (
    <>
      <TopBar title="Avaliar serviço" />

      {loadError && (
        <div className="px-6 pt-4">
          <Alert tone="error">{loadError}</Alert>
        </div>
      )}
      {!profile && !loadError && <p className="px-6 pt-4 text-sm text-slate-500">Carregando…</p>}

      {profile && alreadyReviewed && (
        <div className="flex flex-col gap-3 px-6 pt-4">
          <Alert tone="error">Você já avaliou este profissional.</Alert>
          <Link to={`/p/${slug}`} className="text-brand-700 text-sm font-semibold hover:underline">
            Voltar ao perfil
          </Link>
        </div>
      )}

      {profile && !alreadyReviewed && (
        <form noValidate onSubmit={submit} className="flex flex-1 flex-col px-6 pt-4 pb-6">
          {formError && (
            <div className="mb-4">
              <Alert tone="error">{formError}</Alert>
            </div>
          )}

          <div className="flex items-center gap-3 rounded-2xl bg-slate-50 p-4">
            <Avatar
              src={profile.avatarUrl}
              name={profile.professionalName}
              className="size-14"
              iconSize={26}
            />
            <div className="min-w-0">
              <p className="truncate text-base font-semibold text-slate-900">
                {profile.professionalName}
              </p>
              {place && <p className="truncate text-xs text-slate-500">{place}</p>}
            </div>
          </div>

          <h2 className="mt-6 mb-3 text-center text-lg font-semibold text-slate-900">
            Como foi o serviço?
          </h2>
          <StarRatingInput
            value={rating}
            onChange={(value) => {
              setRating(value)
              setRatingError(null)
            }}
          />
          {ratingError && (
            <p role="alert" className="mt-1 text-center text-xs text-red-600">
              {ratingError}
            </p>
          )}

          <div className="mt-4">
            <TextAreaField
              label="Comentário (opcional)"
              placeholder="Conte como foi o atendimento, o prazo e o resultado."
              maxLength={COMMENT_MAX}
              length={comment.length}
              value={comment}
              onChange={(event) => setComment(event.target.value)}
            />
          </div>
          <p className="mt-3 text-xs text-slate-500">
            Sua avaliação fica pública, com seu nome. Você poderá editá-la depois.
          </p>

          <div className="mt-auto pt-8">
            <Button type="submit" loading={sending}>
              {sending ? 'Enviando…' : 'Enviar avaliação'}
            </Button>
          </div>
        </form>
      )}
    </>
  )
}
