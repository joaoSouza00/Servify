import { apiGet, type Page } from '../../lib/api'
import type { FeedItem } from './types'

export const FEED_PAGE_SIZE = 20

/** US07 — GET /api/feed (público) */
export function getFeed(page: number, categoryId: number | null) {
  const params = new URLSearchParams({ page: String(page), size: String(FEED_PAGE_SIZE) })
  if (categoryId !== null) params.set('categoryId', String(categoryId))
  return apiGet<Page<FeedItem>>(`/feed?${params}`)
}
