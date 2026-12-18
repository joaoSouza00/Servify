import { Navigate, Outlet, useLocation } from 'react-router'
import { useAuth } from '../AuthContext'
import type { Role } from '../types'

/** Rotas que exigem login (e, opcionalmente, um tipo de conta). */
export function RequireAuth({ role }: { role?: Role }) {
  const { status, session } = useAuth()
  const location = useLocation()

  if (status === 'loading') return null
  if (!session) return <Navigate to="/entrar" replace state={{ from: location.pathname }} />
  if (role && session.user.role !== role) return <Navigate to="/" replace />
  return <Outlet />
}
