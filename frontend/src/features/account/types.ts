export type MyReview = {
  id: string
  rating: number
  comment: string | null
  createdAt: string
  updatedAt: string
  provider: { slug: string; professionalName: string; avatarUrl: string | null }
}
