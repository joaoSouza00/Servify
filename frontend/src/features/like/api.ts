import { apiGet, type AuthorizedRequest } from '../../lib/api'
import type { LikeStatus } from './types'

const path = (postId: string) => `/posts/${encodeURIComponent(postId)}/like`

/** US18 — GET /api/posts/{id}/like (público). Sem `request`, vem só o total. */
export function getLikeStatus(postId: string, request: AuthorizedRequest | null) {
  return request ? request<LikeStatus>('GET', path(postId)) : apiGet<LikeStatus>(path(postId))
}

/** US18 — PUT ou DELETE /api/posts/{id}/like */
export function setLike(request: AuthorizedRequest, postId: string, liked: boolean) {
  return request<LikeStatus>(liked ? 'PUT' : 'DELETE', path(postId))
}
