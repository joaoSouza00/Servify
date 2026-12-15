import { useEffect, useState } from 'react'
import { Navigate } from 'react-router'
import { Alert } from '../../../components/ui/Alert'
import { TopBar } from '../../../components/ui/TopBar'
import { errorMessage } from '../../../lib/api'
import { useAuth } from '../../auth/AuthContext'
import { getProviderProfile } from '../api'

/** Atalho de Minha conta para o perfil público do prestador logado. */
export function MyPublicProfilePage() {
  const { request } = useAuth()
  const [target, setTarget] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let active = true
    getProviderProfile(request)
      .then((profile) => {
        if (!active) return
        setTarget(profile.exists && profile.slug ? `/p/${profile.slug}` : '/perfil-profissional')
      })
      .catch((e: unknown) => {
        if (active) setError(errorMessage(e, 'Não foi possível abrir seu perfil.'))
      })
    return () => {
      active = false
    }
  }, [request])

  if (target) return <Navigate to={target} replace />
  return (
    <>
      <TopBar title="Meu perfil" backTo="/conta" />
      <div className="px-4 pt-4">{error && <Alert tone="error">{error}</Alert>}</div>
    </>
  )
}
