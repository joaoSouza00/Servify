import { useEffect, useRef, useState } from 'react'
import { useSearchParams } from 'react-router'
import backIcon from '../../../assets/icons/back.svg'
import mapPinIcon from '../../../assets/icons/map-pin.svg'
import searchIcon from '../../../assets/icons/search.svg'
import slidersIcon from '../../../assets/icons/sliders.svg'
import starIcon from '../../../assets/icons/star.svg'
import xIcon from '../../../assets/icons/x.svg'
import { BottomNav } from '../../../components/BottomNav'
import { PublicHeader } from '../../../components/PublicHeader'
import { Icon } from '../../../components/ui/Icon'
import { errorMessage } from '../../../lib/api'
import { useGoBack } from '../../../lib/useGoBack'
import { getCategories } from '../../provider/api'
import { EmptyState } from '../../provider/components/EmptyState'
import type { Category } from '../../provider/types'
import { searchProviders } from '../api'
import { ProviderResultCard, ProviderResultSkeleton } from '../components/ProviderResultCard'
import { FiltersSheet } from '../components/FiltersSheet'
import {
  EMPTY_FILTERS,
  filtersFromParams,
  filtersToParams,
  hasFilters,
  RATING_OPTIONS,
} from '../filters'
import type { ProviderResult, SearchFilters } from '../types'

const TYPING_DELAY_MS = 400

/** Tela 03 · Buscar profissionais (US12), com os filtros da tela 14 e o vazio da tela 19. */
export function SearchPage() {
  const goBack = useGoBack()
  const [params, setParams] = useSearchParams()
  const filters = filtersFromParams(params)
  const [text, setText] = useState(filters.q)
  const [categories, setCategories] = useState<Category[]>([])
  const [sheetOpen, setSheetOpen] = useState(false)
  const lastQuery = useRef(filters.q)

  useEffect(() => {
    let active = true
    getCategories()
      .then((loaded) => active && setCategories(loaded))
      .catch(() => {
        // Sem categorias, o filtro de categoria some, mas a busca continua.
      })
    return () => {
      active = false
    }
  }, [])

  // A busca do cabeçalho e o botão voltar mudam só a URL; o campo precisa acompanhar.
  useEffect(() => {
    if (filters.q === lastQuery.current) return
    lastQuery.current = filters.q
    setText(filters.q)
  }, [filters.q])

  function apply(next: SearchFilters) {
    lastQuery.current = next.q.trim()
    setParams(filtersToParams(next), { replace: true })
  }

  // Busca enquanto a pessoa digita, mas só depois que ela para por um instante.
  useEffect(() => {
    const timer = setTimeout(() => {
      lastQuery.current = text.trim()
      setParams(
        (previous) => {
          const current = filtersFromParams(previous)
          return text.trim() === current.q ? previous : filtersToParams({ ...current, q: text })
        },
        { replace: true },
      )
    }, TYPING_DELAY_MS)
    return () => clearTimeout(timer)
  }, [text, setParams])

  const category = categories.find((c) => c.id === filters.categoryId)
  const rating = RATING_OPTIONS.find((o) => o.value === filters.minRating)
  const chips = [
    filters.location && { key: 'location', icon: mapPinIcon, label: filters.location },
    category && { key: 'category', icon: null, label: category.name },
    filters.minRating !== null &&
      rating && { key: 'rating', icon: starIcon, label: `Nota ${rating.label}` },
  ].filter(Boolean) as { key: string; icon: string | null; label: string }[]

  return (
    <div className="flex min-h-svh flex-col bg-slate-50">
      <PublicHeader />
      <header className="sticky top-0 z-10 bg-white pb-3 lg:static lg:bg-transparent lg:pt-8">
        <div className="mx-auto max-w-3xl">
          <div className="flex h-14 items-center gap-3 px-4 lg:px-0">
            <button
              type="button"
              onClick={goBack}
              aria-label="Voltar"
              className="-m-2 rounded-full p-2 text-slate-700 hover:bg-slate-100 lg:hidden"
            >
              <Icon src={backIcon} size={24} />
            </button>
            <h1 className="flex-1 text-lg font-semibold text-slate-900 lg:text-2xl">
              Buscar profissionais
            </h1>
            <button
              type="button"
              onClick={() => setSheetOpen(true)}
              aria-label="Filtros"
              className="-m-2 rounded-full p-2 text-slate-700 hover:bg-slate-100"
            >
              <Icon src={slidersIcon} size={24} />
            </button>
          </div>

          <form
            role="search"
            onSubmit={(event) => {
              event.preventDefault()
              apply({ ...filters, q: text })
            }}
            className="px-4 lg:px-0"
          >
            <label className="focus-within:border-brand-700 flex h-12 items-center gap-2 rounded-xl border border-slate-200 bg-slate-50 px-3.5 text-slate-500 focus-within:border-[1.5px] lg:bg-white">
              <Icon src={searchIcon} size={20} />
              <span className="sr-only">Buscar por nome, serviço ou palavra</span>
              <input
                type="search"
                value={text}
                onChange={(event) => setText(event.target.value)}
                placeholder="Ex.: eletricista, pintura, Carlos…"
                className="min-w-0 flex-1 bg-transparent text-sm text-slate-900 outline-none placeholder:text-slate-500 [&::-webkit-search-cancel-button]:hidden"
              />
              {text && (
                <button
                  type="button"
                  onClick={() => {
                    setText('')
                    apply({ ...filters, q: '' })
                  }}
                  aria-label="Limpar busca"
                  className="rounded-full p-1 hover:bg-slate-100"
                >
                  <Icon src={xIcon} size={18} />
                </button>
              )}
            </label>
          </form>

          {chips.length > 0 && (
            <div className="mt-3 flex [scrollbar-width:none] gap-2 overflow-x-auto px-4 lg:px-0">
              {chips.map((chip) => (
                <button
                  key={chip.key}
                  type="button"
                  onClick={() => setSheetOpen(true)}
                  className={`flex h-9 shrink-0 items-center gap-1.5 rounded-full border px-3.5 text-sm font-medium ${
                    chip.key === 'category'
                      ? 'border-brand-700 bg-brand-700 text-white'
                      : 'border-slate-200 bg-white text-slate-700'
                  }`}
                >
                  {chip.icon && (
                    <Icon
                      src={chip.icon}
                      size={16}
                      className={chip.key === 'rating' ? 'text-amber-400' : ''}
                    />
                  )}
                  {chip.label}
                </button>
              ))}
            </div>
          )}
        </div>
      </header>

      <main className="mx-auto w-full max-w-3xl flex-1 px-4 pt-4 pb-28 lg:px-0 lg:pb-12">
        <Results
          key={params.toString()}
          filters={filters}
          onClear={() => {
            setText('')
            apply(EMPTY_FILTERS)
          }}
        />
      </main>

      <FiltersSheet
        open={sheetOpen}
        filters={filters}
        categories={categories}
        onApply={(next) => {
          apply({ ...next, q: text })
          setSheetOpen(false)
        }}
        onClose={() => setSheetOpen(false)}
      />
      <BottomNav />
    </div>
  )
}

type ResultsState = {
  items: ProviderResult[]
  total: number
  nextPage: number | null
  loading: boolean
  error: string | null
}

function Results({ filters, onClear }: { filters: SearchFilters; onClear: () => void }) {
  const [state, setState] = useState<ResultsState>({
    items: [],
    total: 0,
    nextPage: null,
    loading: true,
    error: null,
  })
  const filtersRef = useRef(filters)

  async function load(page: number) {
    setState((s) => ({ ...s, loading: true, error: null }))
    try {
      const result = await searchProviders(filtersRef.current, page)
      setState((s) => ({
        items: page === 0 ? result.content : [...s.items, ...result.content],
        total: result.totalElements,
        nextPage: result.last ? null : result.page + 1,
        loading: false,
        error: null,
      }))
    } catch (error) {
      setState((s) => ({
        ...s,
        loading: false,
        error: errorMessage(error, 'Não foi possível buscar agora. Tente novamente.'),
      }))
    }
  }

  const loadRef = useRef(load)
  loadRef.current = load
  useEffect(() => {
    void loadRef.current(0)
  }, [])

  const firstLoad = state.loading && state.items.length === 0
  const empty = !state.loading && !state.error && state.items.length === 0

  if (empty) {
    return (
      <div className="flex flex-col items-center">
        <EmptyState
          icon={searchIcon}
          title="Nenhum profissional encontrado"
          description="Tente outra palavra, outra cidade ou remova alguns filtros."
        />
        {hasFilters(filters) && (
          <button
            type="button"
            onClick={onClear}
            className="border-brand-700 text-brand-700 hover:bg-brand-50 h-11 rounded-xl border px-6 text-sm font-semibold"
          >
            Limpar filtros
          </button>
        )}
      </div>
    )
  }

  return (
    <>
      <div className="flex items-baseline justify-between gap-3">
        <h2 className="truncate text-base font-semibold text-slate-900">
          {filters.q ? `Resultados para “${filters.q}”` : 'Mais bem avaliados'}
        </h2>
        {!firstLoad && (
          <span className="text-brand-700 shrink-0 text-sm font-medium">
            {state.total} {state.total === 1 ? 'profissional' : 'profissionais'}
          </span>
        )}
      </div>

      <ul className="mt-3 flex flex-col gap-3">
        {state.items.map((provider) => (
          <li key={provider.slug}>
            <ProviderResultCard provider={provider} />
          </li>
        ))}
        {state.loading &&
          Array.from({ length: firstLoad ? 4 : 1 }, (_, i) => (
            <li key={`skeleton-${i}`}>
              <ProviderResultSkeleton />
            </li>
          ))}
      </ul>

      {state.error && (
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

      {!state.loading && state.nextPage !== null && (
        <button
          type="button"
          onClick={() => void load(state.nextPage ?? 0)}
          className="text-brand-700 hover:bg-brand-50 mx-auto mt-4 flex h-10 items-center rounded-xl px-5 text-sm font-semibold"
        >
          Ver mais profissionais
        </button>
      )}
    </>
  )
}
