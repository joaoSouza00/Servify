import type { SearchFilters } from './types'

export const EMPTY_FILTERS: SearchFilters = {
  q: '',
  categoryId: null,
  location: '',
  minRating: null,
}

export const RATING_OPTIONS = [
  { value: null, label: 'Qualquer' },
  { value: 3, label: '3+' },
  { value: 4, label: '4+' },
  { value: 4.5, label: '4.5+' },
]

/** Os filtros ficam na URL (/buscar?q=...&categoryId=...), então a busca pode ser compartilhada. */
export function filtersFromParams(params: URLSearchParams): SearchFilters {
  const categoryId = Number(params.get('categoryId'))
  const minRating = Number(params.get('minRating'))
  return {
    q: params.get('q') ?? '',
    categoryId: Number.isInteger(categoryId) && categoryId > 0 ? categoryId : null,
    location: params.get('location') ?? '',
    minRating: minRating > 0 ? minRating : null,
  }
}

export function filtersToParams(filters: SearchFilters): URLSearchParams {
  const params = new URLSearchParams()
  if (filters.q.trim()) params.set('q', filters.q.trim())
  if (filters.categoryId !== null) params.set('categoryId', String(filters.categoryId))
  if (filters.location.trim()) params.set('location', filters.location.trim())
  if (filters.minRating !== null) params.set('minRating', String(filters.minRating))
  return params
}

export function hasFilters(filters: SearchFilters) {
  return filtersToParams(filters).toString() !== ''
}
