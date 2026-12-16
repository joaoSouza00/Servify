import { apiGet, type AuthorizedRequest } from '../../lib/api'
import type { Photo } from './components/PhotoPicker'
import type { PostData } from './schemas'
import type { Post } from './types'

function postForm(data: PostData) {
  const form = new FormData()
  form.append('description', data.description)
  form.append('categoryId', data.categoryId)
  if (data.priceMin !== null) form.append('priceMin', String(data.priceMin))
  if (data.priceMax !== null) form.append('priceMax', String(data.priceMax))
  return form
}

/** US05 — POST /api/posts (multipart). As imagens vão na ordem; a primeira é a capa. */
export function createPost(request: AuthorizedRequest, data: PostData, images: File[]) {
  const form = postForm(data)
  images.forEach((image) => form.append('images', image))
  return request<Post>('POST', '/posts', form)
}

/**
 * US06 — PUT /api/posts/{id} (multipart). `imageOrder` leva a ordem final das fotos:
 * o id de cada foto mantida e "new" para cada arquivo novo, na mesma ordem de `images`.
 */
export function updatePost(
  request: AuthorizedRequest,
  id: string,
  data: PostData,
  photos: Photo[],
) {
  const form = postForm(data)
  photos.forEach((photo) => {
    if (photo.file) {
      form.append('imageOrder', 'new')
      form.append('images', photo.file)
    } else {
      form.append('imageOrder', photo.id)
    }
  })
  return request<Post>('PUT', `/posts/${encodeURIComponent(id)}`, form)
}

/** US06 — DELETE /api/posts/{id} */
export function deletePost(request: AuthorizedRequest, id: string) {
  return request<void>('DELETE', `/posts/${encodeURIComponent(id)}`)
}

/** US07 — GET /api/posts/{id} (público) */
export function getPost(id: string) {
  return apiGet<Post>(`/posts/${encodeURIComponent(id)}`)
}
