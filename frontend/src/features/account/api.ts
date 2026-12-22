import type { AuthorizedRequest, Page } from '../../lib/api'
import type { AuthResponse, User } from '../auth/types'
import type { AccountData, PasswordData } from './schemas'
import type { MyReview } from './types'

/** US04 — PATCH /api/me */
export function updateAccount(request: AuthorizedRequest, data: AccountData) {
  return request<User>('PATCH', '/me', data)
}

/** US04 — PUT /api/me/password. Devolve uma sessão nova (as anteriores são encerradas). */
export function changePassword(request: AuthorizedRequest, data: PasswordData) {
  return request<AuthResponse>('PUT', '/me/password', {
    currentPassword: data.currentPassword,
    newPassword: data.newPassword,
  })
}

/** US14 — DELETE /api/me. Pede a senha de novo; a API apaga o cookie da sessão. */
export function deleteAccount(request: AuthorizedRequest, password: string) {
  return request<void>('DELETE', '/me', { password })
}

/** GET /api/me/reviews — avaliações que o cliente fez */
export function getMyReviews(request: AuthorizedRequest, page: number) {
  return request<Page<MyReview>>('GET', `/me/reviews?page=${page}&size=10`)
}
