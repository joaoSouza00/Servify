import type { LikeStatus } from './types'

/** Resultado esperado do toque, mostrado antes da resposta da API. */
export function toggleLike({ count, likedByMe }: LikeStatus): LikeStatus {
  return likedByMe
    ? { count: Math.max(count - 1, 0), likedByMe: false }
    : { count: count + 1, likedByMe: true }
}

export function likeLabel({ count, likedByMe }: LikeStatus): string {
  const total = count === 1 ? '1 curtida' : `${count} curtidas`
  return `${likedByMe ? 'Descurtir' : 'Curtir'} publicação (${total})`
}
