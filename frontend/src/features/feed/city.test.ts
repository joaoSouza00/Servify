import { describe, expect, it } from 'vitest'
import { availableCity } from './city'

describe('availableCity', () => {
  it('mantém a cidade que ainda tem publicações', () => {
    expect(availableCity('Canoas', ['Canoas', 'Porto Alegre'])).toBe('Canoas')
  })

  it('volta para todas as cidades quando a lembrada saiu da lista', () => {
    expect(availableCity('Viamão', ['Canoas'])).toBeNull()
    expect(availableCity(null, ['Canoas'])).toBeNull()
  })
})
