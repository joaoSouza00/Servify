import { apiPost } from '../../lib/api'
import type { ForgotPasswordData, LoginData, SignupData } from './schemas'
import type { AuthResponse } from './types'

/** US01 — POST /api/auth/register */
export function register(data: SignupData) {
  return apiPost<AuthResponse>('/auth/register', data)
}

/** US02 — POST /api/auth/login */
export function login(data: LoginData) {
  return apiPost<AuthResponse>('/auth/login', data)
}

let refreshInFlight: Promise<AuthResponse> | null = null

/**
 * US02 — POST /api/auth/refresh, usando o cookie HttpOnly.
 * Chamadas simultâneas compartilham a mesma requisição: o refresh token é de
 * uso único (rotação, ADR-002), e enviá-lo duas vezes faria a API encerrar
 * todas as sessões. Isso acontece, por exemplo, com o StrictMode do React,
 * que roda os efeitos duas vezes em desenvolvimento.
 */
export function refreshSession() {
  refreshInFlight ??= apiPost<AuthResponse>('/auth/refresh').finally(() => {
    refreshInFlight = null
  })
  return refreshInFlight
}

/** US02 — POST /api/auth/logout */
export function logout() {
  return apiPost<void>('/auth/logout')
}

/** US15 — POST /api/auth/password/forgot */
export function requestPasswordReset(data: ForgotPasswordData) {
  return apiPost<void>('/auth/password/forgot', data)
}

/** US15 — POST /api/auth/password/reset */
export function resetPassword(token: string, newPassword: string) {
  return apiPost<void>('/auth/password/reset', { token, newPassword })
}
