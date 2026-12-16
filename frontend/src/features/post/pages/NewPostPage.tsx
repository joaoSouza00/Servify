import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { Alert } from '../../../components/ui/Alert'
import { TopBar } from '../../../components/ui/TopBar'
import { errorMessage } from '../../../lib/api'
import { useAuth } from '../../auth/AuthContext'
import { getCategories, getProviderProfile } from '../../provider/api'
import type { Category } from '../../provider/types'
import { createPost } from '../api'
import { PostForm } from '../components/PostForm'
import type { PostInput } from '../schemas'

/** Tela 10 · Nova publicação (US05). */
export function NewPostPage() {
  const navigate = useNavigate()
  const { request } = useAuth()
  const [categories, setCategories] = useState<Category[] | null>(null)
  const [defaults, setDefaults] = useState<PostInput | null>(null)
  const [hasProfile, setHasProfile] = useState(true)
  const [loadError, setLoadError] = useState<string | null>(null)

  useEffect(() => {
    let active = true
    Promise.all([getCategories(), getProviderProfile(request)])
      .then(([loadedCategories, profile]) => {
        if (!active) return
        setCategories(loadedCategories)
        setHasProfile(profile.exists)
        setDefaults({
          description: '',
          categoryId: profile.categoryId ? String(profile.categoryId) : '',
          priceMin: '',
          priceMax: '',
        })
      })
      .catch((error) => {
        if (active) setLoadError(errorMessage(error, 'Não foi possível carregar a página.'))
      })
    return () => {
      active = false
    }
  }, [request])

  return (
    <>
      <TopBar title="Nova publicação" backTo="/conta" />

      {loadError && (
        <div className="px-6 pt-4">
          <Alert tone="error">{loadError}</Alert>
        </div>
      )}
      {!categories && !loadError && <p className="px-6 pt-4 text-sm text-slate-500">Carregando…</p>}

      {categories && !hasProfile && (
        <div className="flex flex-col gap-3 px-6 pt-4">
          <Alert tone="error">Salve o perfil profissional antes de publicar.</Alert>
          <Link
            to="/perfil-profissional"
            className="text-brand-700 text-sm font-semibold hover:underline"
          >
            Completar perfil profissional
          </Link>
        </div>
      )}

      {categories && defaults && hasProfile && (
        <PostForm
          categories={categories}
          defaultValues={defaults}
          submitLabel="Publicar"
          submittingLabel="Publicando…"
          failureMessage="Não foi possível publicar. Tente novamente."
          onSubmit={async (data, photos) => {
            const post = await createPost(
              request,
              data,
              photos.flatMap((photo) => (photo.file ? [photo.file] : [])),
            )
            navigate(`/p/${post.provider.slug}`, {
              replace: true,
              state: { message: 'Publicação criada!' },
            })
          }}
        />
      )}
    </>
  )
}
