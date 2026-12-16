export type Post = {
  id: string
  description: string
  categoryId: number
  categoryName: string
  priceMin: number | null
  priceMax: number | null
  images: { id: string; position: number; url: string }[]
  provider: {
    id: string
    slug: string
    professionalName: string
    avatarUrl: string | null
    whatsapp: string | null
    ratingAvg: number
    ratingCount: number
  }
  createdAt: string
}
