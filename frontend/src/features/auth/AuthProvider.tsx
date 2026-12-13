import { useCallback, useEffect, useMemo, useRef, useState, type ReactNode } from 'react'
import { ApiError, apiRequest, type AuthorizedRequest, type HttpMethod } from '../../lib/api'
import { logout, refreshSession } from './api'
import { AuthContext, type AuthStatus, type Session } from './AuthContext'
import type { AuthResponse, User } from './types'

const REFRESH_MARGIN_MS = 60_000

/**
 * A sessão fica só em memória (ADR-002). Ao abrir o app, um token novo é pedido
 * à API com o refresh token do cookie HttpOnly, para a sessão sobreviver ao F5.
 */
export function AuthProvider({ children }: { children: ReactNode }) {
  const [status, setStatus] = useState<AuthStatus>('loading')
  const [session, setSession] = useState<Session | null>(null)
  const [expiresIn, setExpiresIn] = useState<number | null>(null)
  const tokenRef = useRef<string | null>(null)

  const signIn = useCallback((response: AuthResponse) => {
    tokenRef.current = response.accessToken
    setSession({ accessToken: response.accessToken, user: response.user })
    setExpiresIn(response.expiresIn)
    setStatus('authenticated')
  }, [])

  const clearSession = useCallback(() => {
    tokenRef.current = null
    setSession(null)
    setExpiresIn(null)
    setStatus('anonymous')
  }, [])

  const signOut = useCallback(async () => {
    try {
      await logout()
    } finally {
      clearSession()
    }
  }, [clearSession])

  const updateUser = useCallback((user: User) => {
    setSession((current) => (current ? { ...current, user } : current))
  }, [])

  /** Se o access token expirou (401), renova a sessão e repete a chamada uma vez. */
  const request: AuthorizedRequest = useCallback(
    async <T,>(method: HttpMethod, path: string, body?: unknown): Promise<T> => {
      try {
        return await apiRequest<T>(method, path, { body, token: tokenRef.current })
      } catch (error) {
        if (!(error instanceof ApiError) || error.status !== 401) throw error
      }
      try {
        const renewed = await refreshSession()
        signIn(renewed)
        return await apiRequest<T>(method, path, { body, token: renewed.accessToken })
      } catch (error) {
        if (error instanceof ApiError && error.status === 401) clearSession()
        throw error
      }
    },
    [signIn, clearSession],
  )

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

  useEffect(() => {
    if (expiresIn === null) return
    const delay = Math.max(expiresIn * 1000 - REFRESH_MARGIN_MS, 0)
    const timer = setTimeout(() => {
      refreshSession().then(signIn).catch(clearSession)
    }, delay)
    return () => clearTimeout(timer)
  }, [expiresIn, session, signIn, clearSession])

  const value = useMemo(
    () => ({ status, session, signIn, signOut, updateUser, request }),
    [status, session, signIn, signOut, updateUser, request],
  )

  return <AuthContext value={value}>{children}</AuthContext>
}
