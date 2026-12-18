import { apiGet, type AuthorizedRequest, type Page } from '../../lib/api'
import type { RatingSummary, Review, ReviewInput } from './types'

/** US09 — POST /api/providers/{slug}/reviews (só clientes) */
export function createReview(request: AuthorizedRequest, slug: string, input: ReviewInput) {
  return request<Review>('POST', `/providers/${encodeURIComponent(slug)}/reviews`, {
    rating: input.rating,
    comment: input.comment.trim() || null,
  })
}

export const REVIEWS_PAGE_SIZE = 10

/** US11 — GET /api/providers/{slug}/reviews (público, mais recentes primeiro) */
export function getReviews(slug: string, page: number) {
  return apiGet<Page<Review>>(
    `/providers/${encodeURIComponent(slug)}/reviews?page=${page}&size=${REVIEWS_PAGE_SIZE}`,
  )
}

/** US11 — GET /api/providers/{slug}/reviews/summary */
export function getRatingSummary(slug: string) {
  return apiGet<RatingSummary>(`/providers/${encodeURIComponent(slug)}/reviews/summary`)
}
