export type Category = {
  id: number
  name: string
  slug: string
  /** Sinônimos separados por vírgula (ex.: "faxina, limpeza"). */
  keywords: string
  featured: boolean
}

export type ProviderProfile = {
  exists: boolean
  slug: string | null
  professionalName: string | null
  categoryId: number | null
  categoryName: string | null
  city: string | null
  neighborhood: string | null
  whatsapp: string | null
  bio: string | null
  avatarUrl: string | null
  completed: boolean
}

/** US08 — GET /api/providers/{slug} */
export type PublicProfile = {
  slug: string
  professionalName: string
  categoryName: string | null
  city: string | null
  neighborhood: string | null
  whatsapp: string | null
  bio: string | null
  avatarUrl: string | null
  ratingAvg: number
  ratingCount: number
  postCount: number
}

/** Item da grade do portfólio: a capa da publicação. */
export type PostSummary = {
  id: string
  description: string
  coverUrl: string
}
