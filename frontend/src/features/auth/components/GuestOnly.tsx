import { Navigate, Outlet } from 'react-router'
import { useAuth } from '../AuthContext'

/** Telas de login e cadastro: quem já está logado vai direto para o início. */
export function GuestOnly() {
  const { status } = useAuth()

  if (status === 'loading') return null
  if (status === 'authenticated') return <Navigate to="/" replace />
  return <Outlet />
}
