import { apiPost } from '../../lib/api'
import type { SignupData } from './schemas'
import type { AuthResponse } from './types'

/** US01 — POST /api/auth/register */
export function register(data: SignupData) {
  return apiPost<AuthResponse>('/auth/register', data)
}
