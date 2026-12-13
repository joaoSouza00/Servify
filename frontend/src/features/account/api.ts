import type { AuthorizedRequest } from '../../lib/api'
import type { AuthResponse, User } from '../auth/types'
import type { AccountData, PasswordData } from './schemas'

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
