import { describe, expect, it } from 'vitest'
import { formatDate, formatPriceInput, formatPriceRange, formatRelative } from './format'

// O Intl usa espaço inseparável entre "R$" e o valor.
const brl = (text: string) => text.replace(/R\$ /g, 'R$\u00a0')

describe('formatPriceRange (RN10)', () => {
  it('sem preço mostra "Sob consulta"', () => {
    expect(formatPriceRange(null, null)).toBe('Sob consulta')
  })

  it('mostra a faixa, o mínimo ou o máximo', () => {
    expect(formatPriceRange(800, 2000)).toBe(brl('R$ 800 – R$ 2.000'))
    expect(formatPriceRange(150, null)).toBe(brl('A partir de R$ 150'))
    expect(formatPriceRange(null, 400.5)).toBe(brl('Até R$ 400,50'))
    expect(formatPriceRange(300, 300)).toBe(brl('R$ 300'))
  })
})

describe('formatPriceInput', () => {
  it('devolve o valor como a pessoa digitaria no campo', () => {
    expect(formatPriceInput(1200.5)).toBe('1.200,5')
    expect(formatPriceInput(null)).toBe('')
  })
})

describe('formatRelative', () => {
  const now = new Date('2026-12-21T12:00:00Z')
  const before = (ms: number) => new Date(now.getTime() - ms).toISOString()
  const minute = 60_000
  const day = 24 * 60 * minute

  it.each([
    [30_000, 'agora'],
    [5 * minute, 'há 5 minutos'],
    [3 * 60 * minute, 'há 3 horas'],
    [day, 'ontem'],
    [3 * day, 'há 3 dias'],
    [14 * day, 'há 2 semanas'],
    [90 * day, 'há 3 meses'],
    [400 * day, 'ano passado'],
  ])('%i ms atrás → %s', (ms, expected) => {
    expect(formatRelative(before(ms), now)).toBe(expected)
  })
})

describe('formatDate', () => {
  it('usa o mês abreviado em português', () => {
    expect(formatDate('2026-10-12T15:00:00Z')).toBe('12 de out. de 2026')
  })
})
