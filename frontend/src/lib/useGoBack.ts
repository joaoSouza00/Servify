import { useLocation, useNavigate } from 'react-router'

/** Volta no histórico; quem abriu um link direto (ex.: pelo WhatsApp) vai para o início. */
export function useGoBack(fallback = '/') {
  const navigate = useNavigate()
  const location = useLocation()
  return () => {
    if (location.key === 'default') navigate(fallback)
    else navigate(-1)
  }
}
