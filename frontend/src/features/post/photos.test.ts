import { describe, expect, it } from 'vitest'
import { moveToCover, replacePhoto } from './photos'

const photos = ['a', 'b', 'c'].map((id) => ({ id, preview: id }))
const ids = (list: { id: string }[]) => list.map((photo) => photo.id)

describe('replacePhoto', () => {
  it('troca a foto e mantém a posição', () => {
    expect(ids(replacePhoto(photos, 'b', { id: 'x', preview: 'x' }))).toEqual(['a', 'x', 'c'])
  })
})

describe('moveToCover', () => {
  it('leva a foto para a primeira posição e mantém a ordem das outras', () => {
    expect(ids(moveToCover(photos, 'c'))).toEqual(['c', 'a', 'b'])
  })

  it('ignora uma foto que não existe', () => {
    expect(ids(moveToCover(photos, 'z'))).toEqual(['a', 'b', 'c'])
  })
})
