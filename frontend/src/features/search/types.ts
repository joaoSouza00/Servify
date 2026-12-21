/** US12 — item de GET /api/providers */
export type ProviderResult = {
  slug: string
  professionalName: string
  avatarUrl: string | null
  categoryName: string
  city: string
  neighborhood: string | null
  ratingAvg: number
  ratingCount: number
  coverUrl: string | null
}

export type SearchFilters = {
  q: string
  categoryId: number | null
  location: string
  minRating: number | null
}
