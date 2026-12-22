import { useEffect, useSyncExternalStore } from 'react'
import { useAuth } from '../auth/AuthContext'
import { getUnreadCount } from './api'

/**
 * Contador de mensagens não lidas (RN26), compartilhado pela barra de baixo e pelo cabeçalho
 * para que a API seja consultada uma vez só, a cada 30 segundos.
 */
const POLL_MS = 30_000

let count = 0
let fetcher: (() => Promise<number>) | null = null
let timer: ReturnType<typeof setInterval> | undefined
const listeners = new Set<() => void>()

function emit(next: number) {
  if (next === count) return
  count = next
  listeners.forEach((listener) => listener())
}

export async function refreshUnread() {
  if (!fetcher) return
  try {
    emit(await fetcher())
  } catch {
    // Sem rede ou sessão expirada: mantém o último valor e tenta na próxima rodada.
  }
}

function subscribe(listener: () => void) {
  listeners.add(listener)
  if (listeners.size === 1) {
    timer = setInterval(refreshUnread, POLL_MS)
    window.addEventListener('focus', refreshUnread)
  }
  return () => {
    listeners.delete(listener)
    if (listeners.size === 0) {
      clearInterval(timer)
      window.removeEventListener('focus', refreshUnread)
    }
  }
}

export function useUnreadMessages(): number {
  const { session, request } = useAuth()
  const loggedIn = session !== null

  useEffect(() => {
    fetcher = loggedIn ? async () => (await getUnreadCount(request)).count : null
    if (loggedIn) void refreshUnread()
    else emit(0)
  }, [loggedIn, request])

  const value = useSyncExternalStore(subscribe, () => count)
  return loggedIn ? value : 0
}
