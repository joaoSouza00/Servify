import { describe, expect, it } from 'vitest'
import { EMPTY_FILTERS, filtersFromParams, filtersToParams, hasFilters } from './filters'

describe('filtros da busca na URL', () => {
  it('ida e volta mantém os filtros', () => {
    const filters = { q: 'pintor', categoryId: 3, location: 'Porto Alegre', minRating: 4.5 }

    const params = filtersToParams(filters)

    expect(params.toString()).toBe('q=pintor&categoryId=3&location=Porto+Alegre&minRating=4.5')
    expect(filtersFromParams(params)).toEqual(filters)
  })

  it('ignora filtros vazios e valores inválidos', () => {
    expect(filtersToParams({ ...EMPTY_FILTERS, q: '   ' }).toString()).toBe('')
    expect(filtersFromParams(new URLSearchParams('categoryId=abc&minRating=-1'))).toEqual(
      EMPTY_FILTERS,
    )
  })

  it('sabe quando há algum filtro ativo', () => {
    expect(hasFilters(EMPTY_FILTERS)).toBe(false)
    expect(hasFilters({ ...EMPTY_FILTERS, minRating: 3 })).toBe(true)
  })
})
