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
