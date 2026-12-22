import { useEffect, useState, type ReactNode } from 'react'
import { Link, useLocation, useParams } from 'react-router'
import cameraIcon from '../../../assets/icons/camera.svg'
import mapPinIcon from '../../../assets/icons/map-pin.svg'
import messageIcon from '../../../assets/icons/message.svg'
import shareIcon from '../../../assets/icons/share.svg'
import whatsappIcon from '../../../assets/icons/whatsapp.svg'
import { BottomNav } from '../../../components/BottomNav'
import { PublicHeader } from '../../../components/PublicHeader'
import { BackLink } from '../../../components/ui/BackLink'
import { StatusMessage } from '../../../components/StatusMessage'
import { Avatar } from '../../../components/ui/Avatar'
import { Icon } from '../../../components/ui/Icon'
import { Toast } from '../../../components/ui/Toast'
import { ApiError, errorMessage } from '../../../lib/api'
import { useGoBack } from '../../../lib/useGoBack'
import { useShare } from '../../../lib/useShare'
import { whatsAppLink } from '../../../lib/whatsapp'
import { useAuth } from '../../auth/AuthContext'
import { getProviderPosts, getPublicProfile } from '../api'
import { EmptyState } from '../components/EmptyState'
import { PortfolioGrid } from '../components/PortfolioGrid'
import { ProfileCover } from '../components/ProfileCover'
import { RatingSummary } from '../components/RatingSummary'
import { ReviewsPanel } from '../../review/components/ReviewsPanel'
import type { PostSummary, PublicProfile } from '../types'

type Tab = 'portfolio' | 'reviews'

type Portfolio = {
  posts: PostSummary[]
  nextPage: number | null
}

type LoadState =
  | { status: 'loading' }
  | { status: 'not-found' }
  | { status: 'error'; message: string }
  | { status: 'ready'; profile: PublicProfile; portfolio: Portfolio }

/** Telas 02 (celular) e 22 (web) · Perfil público do prestador (US08). */
export function PublicProfilePage() {
  const { slug = '' } = useParams()
  const [attempt, setAttempt] = useState(0)

  return (
    <PublicProfileView
      key={`${slug}:${attempt}`}
      slug={slug}
      onRetry={() => setAttempt((n) => n + 1)}
    />
  )
}

function PublicProfileView({ slug, onRetry }: { slug: string; onRetry: () => void }) {
  const [state, setState] = useState<LoadState>({ status: 'loading' })

  useEffect(() => {
    let active = true
    Promise.all([getPublicProfile(slug), getProviderPosts(slug, 0)])
      .then(([profile, page]) => {
        if (!active) return
        setState({
          status: 'ready',
          profile,
          portfolio: { posts: page.content, nextPage: page.last ? null : page.page + 1 },
        })
      })
      .catch((error: unknown) => {
        if (!active) return
        if (error instanceof ApiError && error.status === 404) {
          setState({ status: 'not-found' })
        } else {
          setState({
            status: 'error',
            message: errorMessage(error, 'Não foi possível carregar o perfil.'),
          })
        }
      })
    return () => {
      active = false
    }
  }, [slug])

  return (
    <div className="flex min-h-svh flex-col bg-white lg:bg-slate-50">
      <PublicHeader />
      {state.status === 'loading' && <ProfileSkeleton />}
      {state.status === 'not-found' && (
        <StatusMessage
          title="Perfil não encontrado"
          description="O link pode estar incorreto ou o perfil não existe mais."
        />
      )}
      {state.status === 'error' && (
        <StatusMessage title="Algo deu errado" description={state.message} onRetry={onRetry} />
      )}
      {state.status === 'ready' && (
        <ProfileContent slug={slug} profile={state.profile} initialPortfolio={state.portfolio} />
      )}
    </div>
  )
}

type ProfileContentProps = {
  slug: string
  profile: PublicProfile
  initialPortfolio: Portfolio
}

function ProfileContent({ slug, profile, initialPortfolio }: ProfileContentProps) {
  const location = useLocation()
  const { status, session } = useAuth()
  const goBack = useGoBack()
  const canMessage = session?.user.role !== 'PROVIDER'
  const { notice, share } = useShare(
    (location.state as { message?: string } | null)?.message ?? null,
  )
  const [tab, setTab] = useState<Tab>((location.state as { tab?: Tab } | null)?.tab ?? 'portfolio')
  const [portfolio, setPortfolio] = useState(initialPortfolio)
  const [loadingMore, setLoadingMore] = useState(false)
  const [loadMoreError, setLoadMoreError] = useState<string | null>(null)

  const coverUrl = initialPortfolio.posts[0]?.coverUrl ?? null
  const place = [profile.neighborhood, profile.city].filter(Boolean).join(' · ')

  useEffect(() => {
    const previous = document.title
    document.title = `${profile.professionalName} · Servify`
    return () => {
      document.title = previous
    }
  }, [profile.professionalName])

  function shareProfile() {
    return share(`/p/${slug}`, `${profile.professionalName} no Servify`)
  }

  async function loadMore() {
    if (portfolio.nextPage === null) return
    setLoadingMore(true)
    setLoadMoreError(null)
    try {
      const page = await getProviderPosts(slug, portfolio.nextPage)
      setPortfolio((current) => ({
        posts: [...current.posts, ...page.content],
        nextPage: page.last ? null : page.page + 1,
      }))
    } catch (error) {
      setLoadMoreError(errorMessage(error, 'Não foi possível carregar mais fotos.'))
    } finally {
      setLoadingMore(false)
    }
  }

  return (
    <>
      <main className="mx-auto w-full max-w-[1200px] flex-1 pb-28 lg:grid lg:grid-cols-[360px_minmax(0,1fr)] lg:items-start lg:gap-8 lg:px-6 lg:py-10">
        <BackLink onClick={goBack} className="-mb-4 lg:col-span-2" />
        <aside className="lg:rounded-2xl lg:border lg:border-slate-200 lg:bg-white lg:p-6">
          <ProfileCover
            imageUrl={coverUrl}
            onBack={goBack}
            onShare={shareProfile}
            className="h-[180px] lg:hidden"
          />

          <Avatar
            src={profile.avatarUrl}
            name={profile.professionalName}
            iconSize={44}
            className="relative -mt-16 ml-5 size-[120px] border-4 border-white lg:mt-0 lg:ml-0 lg:size-28 lg:border-0"
          />

          <div className="px-5 pt-4 lg:px-0 lg:pt-5">
            <h1 className="text-2xl leading-[30px] font-bold text-slate-900">
              {profile.professionalName}
            </h1>
            {profile.categoryName && (
              <span className="bg-brand-50 text-brand-700 mt-3 inline-block rounded-md px-2 py-1 text-xs font-medium">
                {profile.categoryName}
              </span>
            )}

            <div className="mt-3 flex flex-wrap items-center gap-x-4 gap-y-2 lg:flex-col lg:items-start">
              {place && (
                <span className="flex items-center gap-1 text-sm text-slate-500">
                  <Icon src={mapPinIcon} size={16} />
                  {place}
                </span>
              )}
              <RatingSummary average={profile.ratingAvg} count={profile.ratingCount} />
            </div>

            {profile.bio && (
              <p className="mt-3 text-sm leading-5 whitespace-pre-line text-slate-500 lg:mt-4">
                {profile.bio}
              </p>
            )}

            <div className="mt-4 flex flex-col gap-3 lg:mt-5">
              {profile.whatsapp && (
                <a
                  href={whatsAppLink(profile.whatsapp, profile.professionalName)}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="bg-brand-700 hover:bg-brand-800 focus-visible:outline-brand-700 flex h-12 items-center justify-center gap-2 rounded-xl px-6 text-sm font-semibold text-white focus-visible:outline-2 focus-visible:outline-offset-2"
                >
                  <Icon src={whatsappIcon} size={20} />
                  Chamar no WhatsApp
                </a>
              )}
              {canMessage && (
                <Link
                  to={`/mensagens/com/${slug}`}
                  className="border-brand-700 text-brand-700 hover:bg-brand-50 focus-visible:outline-brand-700 flex h-12 items-center justify-center gap-2 rounded-xl border px-6 text-sm font-semibold focus-visible:outline-2 focus-visible:outline-offset-2"
                >
                  <Icon src={messageIcon} size={20} />
                  Enviar mensagem
                </Link>
              )}
              <button
                type="button"
                onClick={shareProfile}
                className="border-brand-700 text-brand-700 hover:bg-brand-50 focus-visible:outline-brand-700 hidden h-12 items-center justify-center gap-2 rounded-xl border px-6 text-sm font-semibold focus-visible:outline-2 focus-visible:outline-offset-2 lg:flex"
              >
                <Icon src={shareIcon} size={18} />
                Compartilhar perfil
              </button>
            </div>
          </div>
        </aside>

        <section className="mt-4 lg:mt-0" aria-label="Portfólio e avaliações">
          <ProfileCover
            imageUrl={coverUrl}
            className="mb-4 hidden h-[220px] rounded-2xl lg:block"
          />

          <div
            role="tablist"
            aria-label="Conteúdo do perfil"
            className="flex border-b border-slate-200 lg:gap-6"
          >
            <TabButton id="portfolio" selected={tab === 'portfolio'} onSelect={setTab}>
              Portfólio<span className="hidden lg:inline"> ({profile.postCount})</span>
            </TabButton>
            <TabButton id="reviews" selected={tab === 'reviews'} onSelect={setTab}>
              Avaliações ({profile.ratingCount})
            </TabButton>
          </div>

          <div
            role="tabpanel"
            id={`panel-${tab}`}
            aria-labelledby={`tab-${tab}`}
            className="px-4 pt-4 lg:px-0"
          >
            {tab === 'portfolio' &&
              (portfolio.posts.length === 0 ? (
                <EmptyState
                  icon={cameraIcon}
                  title="Nenhuma publicação ainda"
                  description="Quando este profissional publicar fotos dos serviços, elas aparecem aqui."
                />
              ) : (
                <>
                  <PortfolioGrid posts={portfolio.posts} />
                  {loadMoreError && (
                    <p role="alert" className="mt-4 text-center text-sm text-red-600">
                      {loadMoreError}
                    </p>
                  )}
                  {portfolio.nextPage !== null && (
                    <button
                      type="button"
                      onClick={loadMore}
                      disabled={loadingMore}
                      className="text-brand-700 hover:bg-brand-50 mx-auto mt-4 flex h-10 items-center rounded-xl px-5 text-sm font-semibold disabled:opacity-60"
                    >
                      {loadingMore ? 'Carregando…' : 'Ver mais fotos'}
                    </button>
                  )}
                </>
              ))}
            {tab === 'reviews' && <ReviewsPanel slug={slug} />}
          </div>
        </section>
      </main>

      {status === 'anonymous' && (
        <section className="bg-brand-50 hidden px-6 py-14 text-center lg:block">
          <h2 className="text-lg font-semibold text-slate-900">
            É profissional? Mostre seu trabalho no Servify
          </h2>
          <p className="mt-2 text-sm text-slate-500">
            Crie seu perfil grátis, publique fotos dos seus serviços e receba contatos direto no
            WhatsApp.
          </p>
          <Link
            to="/cadastro"
            className="bg-brand-700 hover:bg-brand-800 mt-6 inline-flex h-12 items-center rounded-xl px-6 text-sm font-semibold text-white"
          >
            Criar meu perfil grátis
          </Link>
        </section>
      )}

      <Toast message={notice} />
      <BottomNav />
    </>
  )
}

type TabButtonProps = {
  id: Tab
  selected: boolean
  onSelect: (tab: Tab) => void
  children: ReactNode
}

function TabButton({ id, selected, onSelect, children }: TabButtonProps) {
  return (
    <button
      type="button"
      role="tab"
      id={`tab-${id}`}
      aria-selected={selected}
      aria-controls={`panel-${id}`}
      onClick={() => onSelect(id)}
      className={`-mb-px h-11 flex-1 border-b-2 text-sm lg:flex-none ${
        selected
          ? 'border-brand-700 text-brand-700 font-semibold'
          : 'border-transparent text-slate-500 hover:text-slate-700'
      }`}
    >
      {children}
    </button>
  )
}

function ProfileSkeleton() {
  return (
    <div
      aria-busy="true"
      aria-label="Carregando perfil"
      className="mx-auto w-full max-w-[1200px] animate-pulse lg:grid lg:grid-cols-[360px_minmax(0,1fr)] lg:gap-8 lg:px-6 lg:py-10"
    >
      <div className="lg:rounded-2xl lg:border lg:border-slate-200 lg:bg-white lg:p-6">
        <div className="h-[180px] bg-slate-200 lg:hidden" />
        <div className="-mt-16 ml-5 size-[120px] rounded-full border-4 border-white bg-slate-200 lg:mt-0 lg:ml-0 lg:size-28" />
        <div className="space-y-3 px-5 pt-4 lg:px-0">
          <div className="h-7 w-48 rounded bg-slate-200" />
          <div className="h-5 w-20 rounded bg-slate-200" />
          <div className="h-4 w-60 rounded bg-slate-200" />
          <div className="h-12 rounded-xl bg-slate-200" />
        </div>
      </div>
      <div className="mt-6 grid grid-cols-3 gap-[5px] px-4 lg:mt-0 lg:grid-cols-4 lg:gap-4 lg:px-0">
        {Array.from({ length: 6 }, (_, i) => (
          <div key={i} className="aspect-square rounded-lg bg-slate-200" />
        ))}
      </div>
    </div>
  )
}
