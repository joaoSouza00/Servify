import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { logout, refreshSession } from './api'
import { AuthContext, type AuthStatus, type Session } from './AuthContext'
import type { AuthResponse } from './types'

/** Renova o access token um minuto antes de expirar. */
const REFRESH_MARGIN_MS = 60_000

/**
 * Guarda a sessão só em memória (ADR-002): o access token nunca vai para o
 * localStorage, onde qualquer script injetado poderia lê-lo. Para a sessão
 * sobreviver a um recarregamento da página, o app pede um token novo à API
 * ao abrir, usando o refresh token que está no cookie HttpOnly.
 */
export function AuthProvider({ children }: { children: ReactNode }) {
  const [status, setStatus] = useState<AuthStatus>('loading')
  const [session, setSession] = useState<Session | null>(null)
  const [expiresIn, setExpiresIn] = useState<number | null>(null)

  const signIn = useCallback((response: AuthResponse) => {
    setSession({ accessToken: response.accessToken, user: response.user })
    setExpiresIn(response.expiresIn)
    setStatus('authenticated')
  }, [])

  const clearSession = useCallback(() => {
    setSession(null)
    setExpiresIn(null)
    setStatus('anonymous')
  }, [])

  const signOut = useCallback(async () => {
    try {
      await logout()
    } finally {
      // Mesmo se a API falhar, a sessão local é encerrada.
      clearSession()
    }
  }, [clearSession])

  // Ao abrir o app: existe uma sessão válida no cookie?
  useEffect(() => {
    let active = true
    refreshSession()
      .then((response) => {
        if (active) signIn(response)
      })
      .catch(() => {
        if (active) clearSession()
      })
    return () => {
      active = false
    }
  }, [signIn, clearSession])

  // Renovação automática antes de o access token expirar (RF03).
  useEffect(() => {
    if (expiresIn === null) return
    const delay = Math.max(expiresIn * 1000 - REFRESH_MARGIN_MS, 0)
    const timer = setTimeout(() => {
      refreshSession().then(signIn).catch(clearSession)
    }, delay)
    return () => clearTimeout(timer)
  }, [expiresIn, session, signIn, clearSession])

  const value = useMemo(
    () => ({ status, session, signIn, signOut }),
    [status, session, signIn, signOut],
  )

  return <AuthContext value={value}>{children}</AuthContext>
}
