import { Navigate, Outlet, useLocation } from 'react-router'
import { useAuth } from '../AuthContext'

/** Telas de login e cadastro: quem entra volta para a tela de onde veio, ou para o início. */
export function GuestOnly() {
  const { status } = useAuth()
  const location = useLocation()
  const from = (location.state as { from?: string } | null)?.from ?? '/'

  if (status === 'loading') return null
  if (status === 'authenticated') return <Navigate to={from} replace />
  return <Outlet />
}
