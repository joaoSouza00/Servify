export type Review = {
  id: string
  rating: number
  comment: string | null
  authorName: string
  createdAt: string
  updatedAt: string
}

export type ReviewInput = {
  rating: number
  comment: string
}

/** US11 — GET /api/providers/{slug}/reviews/summary */
export type RatingSummary = {
  ratingAvg: number
  ratingCount: number
  distribution: { stars: number; count: number }[]
}
