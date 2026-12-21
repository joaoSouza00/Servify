import { apiGet, type Page } from '../../lib/api'
import { filtersToParams } from './filters'
import type { ProviderResult, SearchFilters } from './types'

export const SEARCH_PAGE_SIZE = 20

/** US12 — GET /api/providers (público, filtros combináveis) */
export function searchProviders(filters: SearchFilters, page: number) {
  const params = filtersToParams(filters)
  params.set('page', String(page))
  params.set('size', String(SEARCH_PAGE_SIZE))
  return apiGet<Page<ProviderResult>>(`/providers?${params}`)
}
