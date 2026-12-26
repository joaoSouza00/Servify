import { describe, expect, it } from 'vitest'
import { likeLabel, toggleLike } from './like'

describe('toggleLike', () => {
  it('soma ao curtir e subtrai ao descurtir', () => {
    expect(toggleLike({ count: 2, likedByMe: false })).toEqual({ count: 3, likedByMe: true })
    expect(toggleLike({ count: 3, likedByMe: true })).toEqual({ count: 2, likedByMe: false })
  })

  it('nunca fica negativo', () => {
    expect(toggleLike({ count: 0, likedByMe: true }).count).toBe(0)
  })
})

describe('likeLabel', () => {
  it('descreve a ação e o total', () => {
    expect(likeLabel({ count: 1, likedByMe: false })).toBe('Curtir publicação (1 curtida)')
    expect(likeLabel({ count: 4, likedByMe: true })).toBe('Descurtir publicação (4 curtidas)')
  })
})
