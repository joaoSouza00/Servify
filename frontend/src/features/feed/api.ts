import { apiGet, type AuthorizedRequest, type Page } from '../../lib/api'
import type { FeedItem } from './types'

export const FEED_PAGE_SIZE = 20

/** US07 — GET /api/feed (público). Com `request`, cada item diz se a pessoa logada curtiu. */
export function getFeed(
  page: number,
  categoryId: number | null,
  city: string | null,
  request: AuthorizedRequest | null,
) {
  const params = new URLSearchParams({ page: String(page), size: String(FEED_PAGE_SIZE) })
  if (categoryId !== null) params.set('categoryId', String(categoryId))
  if (city) params.set('city', city)
  const path = `/feed?${params}`
  return request ? request<Page<FeedItem>>('GET', path) : apiGet<Page<FeedItem>>(path)
}

/** US17 — GET /api/feed/cities (público) */
export function getFeedCities() {
  return apiGet<string[]>('/feed/cities')
}
