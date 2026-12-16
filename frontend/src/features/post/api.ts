import { apiGet, type AuthorizedRequest } from '../../lib/api'
import type { PostData } from './schemas'
import type { Post } from './types'

/** US05 — POST /api/posts (multipart). As imagens vão na ordem; a primeira é a capa. */
export function createPost(request: AuthorizedRequest, data: PostData, images: File[]) {
  const form = new FormData()
  form.append('description', data.description)
  form.append('categoryId', data.categoryId)
  if (data.priceMin !== null) form.append('priceMin', String(data.priceMin))
  if (data.priceMax !== null) form.append('priceMax', String(data.priceMax))
  images.forEach((image) => form.append('images', image))
  return request<Post>('POST', '/posts', form)
}

/** US07 — GET /api/posts/{id} (público) */
export function getPost(id: string) {
  return apiGet<Post>(`/posts/${encodeURIComponent(id)}`)
}
