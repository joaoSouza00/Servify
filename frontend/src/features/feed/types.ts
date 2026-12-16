/** US07 — item de GET /api/feed */
export type FeedItem = {
  id: string
  description: string
  categoryName: string
  priceMin: number | null
  priceMax: number | null
  coverUrl: string
  imageCount: number
  createdAt: string
  provider: {
    slug: string
    professionalName: string
    avatarUrl: string | null
    whatsapp: string | null
    ratingAvg: number
    ratingCount: number
  }
}
