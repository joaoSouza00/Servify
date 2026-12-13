export type Category = {
  id: number
  name: string
  slug: string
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
