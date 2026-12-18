import type { AuthorizedRequest } from '../../lib/api'
import type { Review, ReviewInput } from './types'

/** US09 — POST /api/providers/{slug}/reviews (só clientes) */
export function createReview(request: AuthorizedRequest, slug: string, input: ReviewInput) {
  return request<Review>('POST', `/providers/${encodeURIComponent(slug)}/reviews`, {
    rating: input.rating,
    comment: input.comment.trim() || null,
  })
}
