import { useEffect, useRef, useState } from 'react'
import { Link, useLocation } from 'react-router'
import cameraIcon from '../assets/icons/camera.svg'
import searchIcon from '../assets/icons/search.svg'
import { BottomNav } from '../components/BottomNav'
import { PublicHeader } from '../components/PublicHeader'
import { Icon } from '../components/ui/Icon'
import { Logo } from '../components/ui/Logo'
import { Toast } from '../components/ui/Toast'
import { useAuth } from '../features/auth/AuthContext'
import { getFeed, getFeedCities } from '../features/feed/api'
import { CategoryChips } from '../features/feed/components/CategoryChips'
import { CitySelect } from '../features/feed/components/CitySelect'
import { FeedCard, FeedCardSkeleton } from '../features/feed/components/FeedCard'
import { availableCity, loadCity, saveCity } from '../features/feed/city'
import type { FeedItem } from '../features/feed/types'
import { getCategories } from '../features/provider/api'
import { EmptyState } from '../features/provider/components/EmptyState'
import type { Category } from '../features/provider/types'
import { errorMessage } from '../lib/api'
import { useShare } from '../lib/useShare'

const FEED_GRID = 'mt-4 grid grid-cols-1 gap-4 md:grid-cols-2 lg:mt-6 lg:grid-cols-3 lg:gap-6'

/** Tela 01 · Feed (US07). */
export function HomePage() {
  const { status } = useAuth()
  const location = useLocation()
  const { notice, share } = useShare(
    (location.state as { message?: string } | null)?.message ?? null,
  )
  const [categories, setCategories] = useState<Category[]>([])
  const [categoryId, setCategoryId] = useState<number | null>(null)
  const [cities, setCities] = useState<string[]>([])
  const [city, setCity] = useState(loadCity)

  useEffect(() => {
    let active = true
    getCategories()
      .then((loaded) => active && setCategories(loaded))
      .catch(() => {
        // Sem categorias, o feed continua funcionando sem o filtro.
      })
    getFeedCities()
      .then((loaded) => {
        if (!active) return
        setCities(loaded)
        setCity((current) => availableCity(current, loaded))
      })
      .catch(() => {
        if (active) setCity(null)
      })
    return () => {
      active = false
    }
  }, [])

  function changeCity(next: string | null) {
    setCity(next)
    saveCity(next)
  }

  return (
    <div className="flex min-h-svh flex-col bg-slate-50">
      <PublicHeader />
      <header className="sticky top-0 z-10 bg-white lg:hidden">
        <div className="flex h-[58px] items-center justify-between px-4">
          <Logo />
          <div className="flex items-center gap-4">
            {status === 'anonymous' && (
              <Link to="/entrar" className="text-brand-700 text-sm font-semibold">
                Entrar
              </Link>
            )}
            <Link
              to="/buscar"
              aria-label="Buscar profissionais"
              className="-m-2 rounded-full p-2 text-slate-700 hover:bg-slate-100"
            >
              <Icon src={searchIcon} size={24} />
            </Link>
          </div>
        </div>
        {categories.length > 0 && (
          <div className="pb-3">
            <CategoryChips categories={categories} selected={categoryId} onSelect={setCategoryId} />
          </div>
        )}
      </header>

      <main className="mx-auto w-full max-w-[1200px] flex-1 px-4 pt-4 pb-28 lg:px-6 lg:pt-8 lg:pb-12">
        <div className="flex items-center justify-between gap-3">
          <h1 className="shrink-0 text-lg font-semibold text-slate-900 lg:text-2xl">
            Trabalhos recentes
          </h1>
          {cities.length > 0 && <CitySelect cities={cities} value={city} onChange={changeCity} />}
        </div>
        {categories.length > 0 && (
          <div className="mt-4 hidden lg:block">
            <CategoryChips categories={categories} selected={categoryId} onSelect={setCategoryId} />
          </div>
        )}
        {status === 'loading' ? (
          <FeedLoading />
        ) : (
          <FeedList
            key={`${status}:${categoryId}:${city}`}
            categoryId={categoryId}
            city={city}
            onShare={share}
          />
        )}
      </main>

      <Toast message={notice} />
      <BottomNav />
    </div>
  )
}

/** Espera a sessão antes de pedir o feed, para já saber o que a pessoa curtiu. */
function FeedLoading() {
  return (
    <ul className={FEED_GRID}>
      {[0, 1, 2].map((i) => (
        <li key={i}>
          <FeedCardSkeleton />
        </li>
      ))}
    </ul>
  )
}

type FeedState = {
  items: FeedItem[]
  nextPage: number | null
  status: 'loading' | 'idle' | 'error'
  error: string | null
}

type FeedListProps = {
  categoryId: number | null
  city: string | null
  onShare: (path: string, title: string) => void
}

function FeedList({ categoryId, city, onShare }: FeedListProps) {
  const { session, request } = useAuth()
  const [state, setState] = useState<FeedState>({
    items: [],
    nextPage: 0,
    status: 'loading',
    error: null,
  })
  const sentinel = useRef<HTMLDivElement>(null)
  const loading = useRef(false)

  async function load(page: number) {
    if (loading.current) return
    loading.current = true
    setState((s) => ({ ...s, status: 'loading', error: null }))
    try {
      const result = await getFeed(page, categoryId, city, session ? request : null)
      setState((s) => ({
        items: page === 0 ? result.content : [...s.items, ...result.content],
        nextPage: result.last ? null : result.page + 1,
        status: 'idle',
        error: null,
      }))
    } catch (error) {
      setState((s) => ({
        ...s,
        status: 'error',
        error: errorMessage(error, 'Não foi possível carregar o feed.'),
      }))
    } finally {
      loading.current = false
    }
  }

  const loadRef = useRef(load)
  loadRef.current = load

  useEffect(() => {
    void loadRef.current(0)
  }, [])

  useEffect(() => {
    const node = sentinel.current
    if (!node || state.status !== 'idle' || state.nextPage === null) return
    const nextPage = state.nextPage
    const observer = new IntersectionObserver(
      (entries) => {
        if (entries.some((entry) => entry.isIntersecting)) void loadRef.current(nextPage)
      },
      { rootMargin: '600px' },
    )
    observer.observe(node)
    return () => observer.disconnect()
  }, [state.status, state.nextPage])

  const firstLoad = state.items.length === 0

  if (firstLoad && state.status === 'idle') {
    return (
      <EmptyState
        icon={cameraIcon}
        title="Nenhum trabalho por aqui ainda"
        description={
          categoryId === null && city === null
            ? 'Quando os profissionais publicarem fotos dos serviços, elas aparecem aqui.'
            : 'Ainda não há publicações com esses filtros.'
        }
      />
    )
  }

  return (
    <>
      <ul className={FEED_GRID}>
        {state.items.map((item) => (
          <li key={item.id}>
            <FeedCard item={item} onShare={onShare} />
          </li>
        ))}
        {state.status === 'loading' &&
          Array.from({ length: firstLoad ? 3 : 1 }, (_, i) => (
            <li key={`skeleton-${i}`}>
              <FeedCardSkeleton />
            </li>
          ))}
      </ul>

      {state.status === 'error' && (
        <div className="mt-6 flex flex-col items-center gap-3 text-center">
          <p role="alert" className="text-sm text-red-600">
            {state.error}
          </p>
          <button
            type="button"
            onClick={() => void load(state.nextPage ?? 0)}
            className="bg-brand-700 hover:bg-brand-800 rounded-xl px-5 py-2.5 text-sm font-semibold text-white"
          >
            Tentar novamente
          </button>
        </div>
      )}

      <div ref={sentinel} aria-hidden="true" />
      {state.nextPage === null && !firstLoad && (
        <p className="mt-8 text-center text-sm text-slate-500">Você chegou ao fim do feed.</p>
      )}
    </>
  )
}
