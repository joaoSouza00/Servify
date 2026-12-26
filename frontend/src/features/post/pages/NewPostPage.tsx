import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { Alert } from '../../../components/ui/Alert'
import { errorMessage } from '../../../lib/api'
import { useAuth } from '../../auth/AuthContext'
import { getCategories, getProviderProfile } from '../../provider/api'
import type { Category, ProviderProfile } from '../../provider/types'
import { createPost } from '../api'
import { PostEditorLayout } from '../components/PostEditorLayout'
import { PostForm } from '../components/PostForm'
import type { PostInput } from '../schemas'

/** Tela 10 · Nova publicação (US05). */
export function NewPostPage() {
  const navigate = useNavigate()
  const { request } = useAuth()
  const [categories, setCategories] = useState<Category[] | null>(null)
  const [defaults, setDefaults] = useState<PostInput | null>(null)
  const [profile, setProfile] = useState<ProviderProfile | null>(null)
  const [loadError, setLoadError] = useState<string | null>(null)

  useEffect(() => {
    let active = true
    Promise.all([getCategories(), getProviderProfile(request)])
      .then(([loadedCategories, loadedProfile]) => {
        if (!active) return
        setCategories(loadedCategories)
        setProfile(loadedProfile)
        setDefaults({
          description: '',
          categoryId: loadedProfile.categoryId ? String(loadedProfile.categoryId) : '',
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
    <PostEditorLayout title="Nova publicação" backTo="/conta">
      {loadError && (
        <div className="mx-auto w-full max-w-[1200px] px-6 pt-4">
          <Alert tone="error">{loadError}</Alert>
        </div>
      )}
      {!categories && !loadError && (
        <p className="mx-auto w-full max-w-[1200px] px-6 pt-4 text-sm text-slate-500">
          Carregando…
        </p>
      )}

      {profile && !profile.exists && (
        <div className="mx-auto flex w-full max-w-[1200px] flex-col gap-3 px-6 pt-4">
          <Alert tone="error">Salve o perfil profissional antes de publicar.</Alert>
          <Link
            to="/perfil-profissional"
            className="text-brand-700 text-sm font-semibold hover:underline"
          >
            Completar perfil profissional
          </Link>
        </div>
      )}

      {categories && defaults && profile?.exists && (
        <PostForm
          author={{ name: profile.professionalName ?? '', avatarUrl: profile.avatarUrl }}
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
    </PostEditorLayout>
  )
}
