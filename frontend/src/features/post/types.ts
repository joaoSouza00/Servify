export type Post = {
  id: string
  description: string
  categoryId: number
  categoryName: string
  priceMin: number | null
  priceMax: number | null
  images: { position: number; url: string }[]
  provider: {
    slug: string
    professionalName: string
    avatarUrl: string | null
    whatsapp: string | null
    ratingAvg: number
    ratingCount: number
  }
  createdAt: string
}
