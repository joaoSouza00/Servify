import { describe, expect, it } from 'vitest'
import { ratingLabel, reviewCountLabel } from './rating'

describe('ratingLabel (RN17)', () => {
  it('sem avaliações mostra "Novo"', () => {
    expect(ratingLabel(0, 0)).toBe('Novo')
  })

  it('mostra a média com uma casa decimal', () => {
    expect(ratingLabel(4.5, 2)).toBe('4,5')
    expect(ratingLabel(5, 1)).toBe('5,0')
  })
})

describe('reviewCountLabel', () => {
  it('concorda com o número', () => {
    expect(reviewCountLabel(1)).toBe('1 avaliação')
    expect(reviewCountLabel(87)).toBe('87 avaliações')
  })
})
