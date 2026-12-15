import { useEffect, useState, type ReactNode } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router'
import cameraIcon from '../../../assets/icons/camera.svg'
import mapPinIcon from '../../../assets/icons/map-pin.svg'
import shareIcon from '../../../assets/icons/share.svg'
import starIcon from '../../../assets/icons/star.svg'
import userIcon from '../../../assets/icons/user.svg'
import whatsappIcon from '../../../assets/icons/whatsapp.svg'
import { PublicHeader } from '../../../components/PublicHeader'
import { Icon } from '../../../components/ui/Icon'
import { ApiError, errorMessage } from '../../../lib/api'
import { whatsAppLink } from '../../../lib/whatsapp'
import { useAuth } from '../../auth/AuthContext'
import { getProviderPosts, getPublicProfile } from '../api'
import { EmptyState } from '../components/EmptyState'
import { PortfolioGrid } from '../components/PortfolioGrid'
import { ProfileCover } from '../components/ProfileCover'
import { RatingSummary } from '../components/RatingSummary'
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
        <Message
          title="Perfil não encontrado"
          description="O link pode estar incorreto ou o perfil não existe mais."
        />
      )}
      {state.status === 'error' && (
        <Message title="Algo deu errado" description={state.message} onRetry={onRetry} />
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
  const navigate = useNavigate()
  const location = useLocation()
  const { status } = useAuth()
  const [tab, setTab] = useState<Tab>('portfolio')
  const [portfolio, setPortfolio] = useState(initialPortfolio)
  const [loadingMore, setLoadingMore] = useState(false)
  const [loadMoreError, setLoadMoreError] = useState<string | null>(null)
  const [notice, setNotice] = useState<string | null>(
    (location.state as { message?: string } | null)?.message ?? null,
  )

  const coverUrl = initialPortfolio.posts[0]?.coverUrl ?? null
  const place = [profile.neighborhood, profile.city].filter(Boolean).join(' · ')

  useEffect(() => {
    const previous = document.title
    document.title = `${profile.professionalName} · Servify`
    return () => {
      document.title = previous
    }
  }, [profile.professionalName])

  useEffect(() => {
    if (!notice) return
    const timer = setTimeout(() => setNotice(null), 2500)
    return () => clearTimeout(timer)
  }, [notice])

  function goBack() {
    // Quem abriu o link direto (ex.: pelo WhatsApp) não tem página anterior no app.
    if (location.key === 'default') navigate('/')
    else navigate(-1)
  }

  async function share() {
    const url = `${window.location.origin}/p/${slug}`
    if (navigator.share) {
      try {
        await navigator.share({ title: `${profile.professionalName} no Servify`, url })
      } catch {
        // Compartilhamento cancelado pelo usuário.
      }
      return
    }
    try {
      await navigator.clipboard.writeText(url)
      setNotice('Link do perfil copiado!')
    } catch {
      setNotice('Não foi possível copiar o link.')
    }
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
      <main className="mx-auto w-full max-w-[1200px] flex-1 pb-10 lg:grid lg:grid-cols-[360px_minmax(0,1fr)] lg:items-start lg:gap-8 lg:px-6 lg:py-10">
        <aside className="lg:rounded-2xl lg:border lg:border-slate-200 lg:bg-white lg:p-6">
          <ProfileCover
            imageUrl={coverUrl}
            onBack={goBack}
            onShare={share}
            className="h-[180px] lg:hidden"
          />

          <div className="relative -mt-16 ml-5 size-[120px] overflow-hidden rounded-full border-4 border-white bg-slate-200 lg:mt-0 lg:ml-0 lg:size-28 lg:border-0">
            {profile.avatarUrl ? (
              <img
                src={profile.avatarUrl}
                alt={`Foto de ${profile.professionalName}`}
                className="size-full object-cover"
              />
            ) : (
              <span className="flex size-full items-center justify-center text-slate-500">
                <Icon src={userIcon} size={44} />
              </span>
            )}
          </div>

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
              <button
                type="button"
                onClick={share}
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
            {tab === 'reviews' && profile.ratingCount === 0 && (
              <EmptyState
                icon={starIcon}
                title="Ainda sem avaliações"
                description="Este profissional ainda não recebeu avaliações."
              />
            )}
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

      {notice && (
        <p
          role="status"
          className="fixed inset-x-0 bottom-6 mx-auto w-fit rounded-full bg-slate-900 px-4 py-2 text-sm text-white shadow-lg"
        >
          {notice}
        </p>
      )}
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

type MessageProps = {
  title: string
  description: string
  onRetry?: () => void
}

function Message({ title, description, onRetry }: MessageProps) {
  return (
    <main className="flex flex-1 flex-col items-center justify-center gap-3 p-6 text-center">
      <h1 className="text-xl font-semibold text-slate-900">{title}</h1>
      <p className="max-w-sm text-sm text-slate-500">{description}</p>
      {onRetry && (
        <button
          type="button"
          onClick={onRetry}
          className="bg-brand-700 hover:bg-brand-800 rounded-xl px-5 py-2.5 text-sm font-semibold text-white"
        >
          Tentar novamente
        </button>
      )}
      <Link to="/" className="text-brand-700 text-sm font-semibold hover:underline">
        Voltar ao início
      </Link>
    </main>
  )
}
