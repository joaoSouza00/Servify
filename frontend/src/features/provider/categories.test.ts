import { describe, expect, it } from 'vitest'
import { matchCategories } from './categories'
import type { Category } from './types'

const category = (id: number, name: string, slug: string, keywords = ''): Category => ({
  id,
  name,
  slug,
  keywords,
  featured: false,
})

const categories = [
  category(18, 'Outros', 'outros'),
  category(7, 'Diarista', 'diarista', 'faxina, faxineira, limpeza'),
  category(1, 'Eletricista', 'eletricista', 'eletrica, tomada'),
  category(80, 'Eletricista automotivo', 'eletricista-automotivo', 'bateria'),
  category(16, 'Mecânico', 'mecanico', 'carro, oficina'),
  category(81, 'Mecânico de motos', 'mecanico-de-motos', 'moto'),
]

const names = (query: string) => matchCategories(categories, query).map((m) => m.category.name)

describe('matchCategories', () => {
  it('sem texto lista todas em ordem alfabética, com Outros no fim', () => {
    expect(names('')).toEqual([
      'Diarista',
      'Eletricista',
      'Eletricista automotivo',
      'Mecânico',
      'Mecânico de motos',
      'Outros',
    ])
  })

  it('ignora acentos e maiúsculas', () => {
    expect(names('MECANICO')).toEqual(['Mecânico', 'Mecânico de motos'])
  })

  it('acha pelo começo de qualquer palavra do nome', () => {
    expect(names('motos')).toEqual(['Mecânico de motos'])
  })

  it('acha pelos sinônimos e diz qual sinônimo bateu', () => {
    expect(matchCategories(categories, 'faxin')).toEqual([
      { category: categories[1], keyword: 'faxina' },
    ])
  })

  it('quem tem uma palavra começando com o texto vem antes de quem só contém', () => {
    const list = [category(1, 'Cobrador', 'cobrador'), category(2, 'Mestre de obras', 'mestre')]
    expect(matchCategories(list, 'obra').map((m) => m.category.name)).toEqual([
      'Mestre de obras',
      'Cobrador',
    ])
  })

  it('empates ficam em ordem alfabética', () => {
    expect(names('eletric')).toEqual(['Eletricista', 'Eletricista automotivo'])
  })

  it('sem resultado devolve lista vazia', () => {
    expect(names('astronauta')).toEqual([])
  })
})
