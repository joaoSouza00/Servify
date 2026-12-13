import { apiGet, type AuthorizedRequest } from '../../lib/api'
import type { ProviderProfileData } from './schemas'
import type { Category, ProviderProfile } from './types'

export function getCategories() {
  return apiGet<Category[]>('/categories')
}

/** US03 — GET /api/me/provider-profile */
export function getProviderProfile(request: AuthorizedRequest) {
  return request<ProviderProfile>('GET', '/me/provider-profile')
}

/** US03 — PUT /api/me/provider-profile */
export function saveProviderProfile(request: AuthorizedRequest, data: ProviderProfileData) {
  return request<ProviderProfile>('PUT', '/me/provider-profile', data)
}

/** US05 — PUT /api/me/provider-profile/avatar (multipart) */
export function changeAvatar(request: AuthorizedRequest, file: File) {
  const form = new FormData()
  form.append('avatar', file)
  return request<ProviderProfile>('PUT', '/me/provider-profile/avatar', form)
}
