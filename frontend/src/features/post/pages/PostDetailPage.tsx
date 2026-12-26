import { useEffect, useState } from 'react'
import { Link, useLocation, useParams } from 'react-router'
import backIcon from '../../../assets/icons/back.svg'
import shareIcon from '../../../assets/icons/share.svg'
import tagIcon from '../../../assets/icons/tag.svg'
import whatsappIcon from '../../../assets/icons/whatsapp.svg'
import { PublicHeader } from '../../../components/PublicHeader'
import { BackLink } from '../../../components/ui/BackLink'
import { StatusMessage } from '../../../components/StatusMessage'
import { Avatar } from '../../../components/ui/Avatar'
import { ConfirmDialog } from '../../../components/ui/ConfirmDialog'
import { Icon } from '../../../components/ui/Icon'
import { OverlayButton } from '../../../components/ui/OverlayButton'
import { Toast } from '../../../components/ui/Toast'
import { ApiError, errorMessage } from '../../../lib/api'
import { formatDate, formatPriceRange } from '../../../lib/format'
import { useGoBack } from '../../../lib/useGoBack'
import { useShare } from '../../../lib/useShare'
import { whatsAppLink } from '../../../lib/whatsapp'
import { useAuth } from '../../auth/AuthContext'
import { PostLikes } from '../../like/components/PostLikes'
import { RatingSummary } from '../../provider/components/RatingSummary'
import { getPost } from '../api'
import { ImageCarousel } from '../components/ImageCarousel'
import { PostActionsMenu } from '../components/PostActionsMenu'
import type { Post } from '../types'
import { useDeletePost } from '../useDeletePost'

type LoadState =
  | { status: 'loading' }
  | { status: 'not-found' }
  | { status: 'error'; message: string }
  | { status: 'ready'; post: Post }

/** Tela 11 · Detalhe da publicação (US07, RF14). */
export function PostDetailPage() {
  const { id = '' } = useParams()
  const [attempt, setAttempt] = useState(0)
  return <PostDetail key={`${id}:${attempt}`} id={id} onRetry={() => setAttempt((n) => n + 1)} />
}

function PostDetail({ id, onRetry }: { id: string; onRetry: () => void }) {
  const [state, setState] = useState<LoadState>({ status: 'loading' })

  useEffect(() => {
    let active = true
    getPost(id)
      .then((post) => active && setState({ status: 'ready', post }))
      .catch((error: unknown) => {
        if (!active) return
        if (error instanceof ApiError && (error.status === 404 || error.status === 400)) {
          setState({ status: 'not-found' })
        } else {
          setState({
            status: 'error',
            message: errorMessage(error, 'Não foi possível carregar a publicação.'),
          })
        }
      })
    return () => {
      active = false
    }
  }, [id])

  return (
    <div className="flex min-h-svh flex-col bg-white lg:bg-slate-50">
      <PublicHeader />
      {state.status === 'loading' && <DetailSkeleton />}
      {state.status === 'not-found' && (
        <StatusMessage
          title="Publicação não encontrada"
          description="Ela pode ter sido removida pelo profissional."
        />
      )}
      {state.status === 'error' && (
        <StatusMessage title="Algo deu errado" description={state.message} onRetry={onRetry} />
      )}
      {state.status === 'ready' && <PostContent post={state.post} />}
    </div>
  )
}

function PostContent({ post }: { post: Post }) {
  const goBack = useGoBack()
  const location = useLocation()
  const { session } = useAuth()
  const { notice, share } = useShare(
    (location.state as { message?: string } | null)?.message ?? null,
  )
  const deletion = useDeletePost(post)
  const { provider } = post
  const isOwner = session?.user.id === provider.id
  const profileUrl = `/p/${provider.slug}`

  useEffect(() => {
    const previous = document.title
    document.title = `${post.categoryName} · ${provider.professionalName} · Servify`
    return () => {
      document.title = previous
    }
  }, [post.categoryName, provider.professionalName])

  const whatsapp = provider.whatsapp && (
    <a
      href={whatsAppLink(provider.whatsapp, provider.professionalName)}
      target="_blank"
      rel="noopener noreferrer"
      className="bg-brand-700 hover:bg-brand-800 focus-visible:outline-brand-700 flex h-12 w-full items-center justify-center gap-2 rounded-xl px-6 text-sm font-semibold text-white focus-visible:outline-2 focus-visible:outline-offset-2"
    >
      <Icon src={whatsappIcon} size={20} />
      Chamar no WhatsApp
    </a>
  )

  return (
    <>
      <main className="mx-auto w-full max-w-[1200px] flex-1 pb-28 lg:grid lg:grid-cols-[minmax(0,1fr)_400px] lg:items-start lg:gap-8 lg:px-6 lg:py-10">
        <BackLink onClick={goBack} className="-mb-4 lg:col-span-2" />
        <ImageCarousel
          images={post.images}
          alt={post.description}
          className="h-[360px] lg:aspect-square lg:h-auto lg:rounded-2xl"
        >
          <OverlayButton
            icon={backIcon}
            label="Voltar"
            onClick={goBack}
            className="absolute top-4 left-4 lg:hidden"
          />
          <div className="absolute top-4 right-4 flex gap-2">
            <OverlayButton
              icon={shareIcon}
              label="Compartilhar publicação"
              onClick={() =>
                share(`/publicacao/${post.id}`, `${provider.professionalName} no Servify`)
              }
            />
            {isOwner && (
              <PostActionsMenu postId={post.id} onDelete={deletion.ask} className="relative" />
            )}
          </div>
        </ImageCarousel>

        <div className="px-5 pt-4 lg:rounded-2xl lg:border lg:border-slate-200 lg:bg-white lg:p-6">
          <div className="flex items-center gap-3">
            <Link to={profileUrl} className="flex min-w-0 flex-1 items-center gap-3">
              <Avatar src={provider.avatarUrl} name={provider.professionalName} />
              <span className="flex min-w-0 flex-col">
                <span className="truncate text-base font-semibold text-slate-900">
                  {provider.professionalName}
                </span>
                <RatingSummary average={provider.ratingAvg} count={provider.ratingCount} compact />
              </span>
            </Link>
            <Link
              to={profileUrl}
              className="text-brand-700 shrink-0 text-sm font-semibold hover:underline"
            >
              Ver perfil
            </Link>
          </div>

          <PostLikes postId={post.id} />

          <p className="mt-1 text-[15px] leading-6 whitespace-pre-line text-slate-700">
            {post.description}
          </p>

          <dl className="mt-4 flex flex-col gap-3 rounded-xl bg-slate-50 p-4 text-sm">
            <div className="flex items-center justify-between gap-3">
              <dt className="text-slate-500">Faixa de preço</dt>
              <dd className="text-brand-700 flex items-center gap-1.5 text-base font-semibold">
                <Icon src={tagIcon} size={18} />
                {formatPriceRange(post.priceMin, post.priceMax)}
              </dd>
            </div>
            <div className="flex items-center justify-between gap-3">
              <dt className="text-slate-500">Categoria</dt>
              <dd className="bg-brand-50 text-brand-700 rounded-md px-2 py-1 text-xs font-medium">
                {post.categoryName}
              </dd>
            </div>
          </dl>

          <p className="mt-4 text-xs text-slate-500">Publicado em {formatDate(post.createdAt)}</p>

          {whatsapp && <div className="mt-6 hidden lg:block">{whatsapp}</div>}
        </div>
      </main>

      {whatsapp && (
        <div className="fixed inset-x-0 bottom-0 z-20 border-t border-slate-200 bg-white px-5 pt-3 pb-[max(12px,env(safe-area-inset-bottom))] lg:hidden">
          {whatsapp}
        </div>
      )}

      <Toast message={notice} />
      <ConfirmDialog {...deletion.dialog} />
    </>
  )
}

function DetailSkeleton() {
  return (
    <div
      aria-busy="true"
      aria-label="Carregando publicação"
      className="mx-auto w-full max-w-[1200px] animate-pulse lg:grid lg:grid-cols-[minmax(0,1fr)_400px] lg:gap-8 lg:px-6 lg:py-10"
    >
      <div className="h-[360px] bg-slate-200 lg:aspect-square lg:h-auto lg:rounded-2xl" />
      <div className="space-y-4 px-5 pt-4 lg:px-0 lg:pt-0">
        <div className="flex items-center gap-3">
          <div className="size-10 rounded-full bg-slate-200" />
          <div className="h-4 w-40 rounded bg-slate-200" />
        </div>
        <div className="h-4 w-full rounded bg-slate-200" />
        <div className="h-4 w-2/3 rounded bg-slate-200" />
        <div className="h-24 rounded-xl bg-slate-200" />
      </div>
    </div>
  )
}
