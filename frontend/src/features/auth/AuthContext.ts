import { createContext, useContext } from 'react'
import type { AuthorizedRequest } from '../../lib/api'
import type { AuthResponse, User } from './types'

export type Session = {
  accessToken: string
  user: User
}

/**
 * - `loading`: verificando se existe uma sessão (cookie de refresh) ao abrir o app;
 * - `authenticated` / `anonymous`: resultado dessa verificação ou de login/logout.
 */
export type AuthStatus = 'loading' | 'authenticated' | 'anonymous'

export type AuthContextValue = {
  status: AuthStatus
  session: Session | null
  signIn: (response: AuthResponse) => void
  signOut: () => Promise<void>
  updateUser: (user: User) => void
  request: AuthorizedRequest
}

export const AuthContext = createContext<AuthContextValue | null>(null)

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth deve ser usado dentro de <AuthProvider>.')
  }
  return context
}
