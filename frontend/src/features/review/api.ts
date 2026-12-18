import { ApiError, apiGet, type AuthorizedRequest, type Page } from '../../lib/api'
import type { RatingSummary, Review, ReviewInput } from './types'

function reviewBody(input: ReviewInput) {
  return { rating: input.rating, comment: input.comment.trim() || null }
}

/** US09 — POST /api/providers/{slug}/reviews (só clientes) */
export function createReview(request: AuthorizedRequest, slug: string, input: ReviewInput) {
  return request<Review>(
    'POST',
    `/providers/${encodeURIComponent(slug)}/reviews`,
    reviewBody(input),
  )
}

/** US10 — a avaliação do cliente logado para este prestador, ou null se ainda não avaliou. */
export async function getMyReview(request: AuthorizedRequest, slug: string) {
  try {
    return await request<Review>('GET', `/providers/${encodeURIComponent(slug)}/reviews/mine`)
  } catch (error) {
    if (error instanceof ApiError && error.status === 404) return null
    throw error
  }
}

/** US10 — PUT /api/reviews/{id} */
export function updateReview(request: AuthorizedRequest, id: string, input: ReviewInput) {
  return request<Review>('PUT', `/reviews/${encodeURIComponent(id)}`, reviewBody(input))
}

/** US10 — DELETE /api/reviews/{id} */
export function deleteReview(request: AuthorizedRequest, id: string) {
  return request<void>('DELETE', `/reviews/${encodeURIComponent(id)}`)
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
