import { useCallback, useMemo, useState, type ReactNode } from 'react'
import { AuthContext, type Session } from './AuthContext'
import type { AuthResponse } from './types'

/**
 * Guarda a sessão só em memória (ADR-002): o access token nunca vai para o
 * localStorage, onde qualquer script injetado poderia lê-lo.
 * Ao recarregar a página a sessão se perde; a renovação pelo refresh token
 * (cookie HttpOnly) entra na US02.
 */
export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(null)

  const signIn = useCallback((response: AuthResponse) => {
    setSession({ accessToken: response.accessToken, user: response.user })
  }, [])

  const signOut = useCallback(() => setSession(null), [])

  const value = useMemo(() => ({ session, signIn, signOut }), [session, signIn, signOut])

  return <AuthContext value={value}>{children}</AuthContext>
}
