import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router'
import trashIcon from '../../../assets/icons/trash.svg'
import { Alert } from '../../../components/ui/Alert'
import { ConfirmDialog } from '../../../components/ui/ConfirmDialog'
import { Icon } from '../../../components/ui/Icon'
import { errorMessage } from '../../../lib/api'
import { formatPriceInput } from '../../../lib/format'
import { useAuth } from '../../auth/AuthContext'
import { getCategories } from '../../provider/api'
import type { Category } from '../../provider/types'
import { getPost, updatePost } from '../api'
import { PostEditorLayout } from '../components/PostEditorLayout'
import { PostForm } from '../components/PostForm'
import type { Post } from '../types'
import { useDeletePost } from '../useDeletePost'
import { imageUrl } from '../../../lib/imageUrl'

/** Tela 12 · Editar publicação (US06). */
export function EditPostPage() {
  const { id = '' } = useParams()
  const navigate = useNavigate()
  const { request, session } = useAuth()
  const [post, setPost] = useState<Post | null>(null)
  const [categories, setCategories] = useState<Category[] | null>(null)
  const [loadError, setLoadError] = useState<string | null>(null)
  const deletion = useDeletePost(post)

  useEffect(() => {
    let active = true
    Promise.all([getPost(id), getCategories()])
      .then(([loadedPost, loadedCategories]) => {
        if (!active) return
        setPost(loadedPost)
        setCategories(loadedCategories)
      })
      .catch((error) => {
        if (active) setLoadError(errorMessage(error, 'Não foi possível carregar a publicação.'))
      })
    return () => {
      active = false
    }
  }, [id])

  const isOwner = post !== null && session?.user.id === post.provider.id

  return (
    <PostEditorLayout title="Editar publicação">
      {loadError && (
        <div className="mx-auto w-full max-w-[1200px] px-6 pt-4">
          <Alert tone="error">{loadError}</Alert>
        </div>
      )}
      {!post && !loadError && (
        <p className="mx-auto w-full max-w-[1200px] px-6 pt-4 text-sm text-slate-500">
          Carregando…
        </p>
      )}

      {post && !isOwner && (
        <div className="mx-auto w-full max-w-[1200px] px-6 pt-4">
          <Alert tone="error">Você só pode editar as suas publicações.</Alert>
        </div>
      )}

      {post && categories && isOwner && (
        <PostForm
          author={{
            name: post.provider.professionalName,
            avatarUrl: post.provider.avatarUrl,
          }}
          categories={categories}
          defaultValues={{
            description: post.description,
            categoryId: String(post.categoryId),
            priceMin: formatPriceInput(post.priceMin),
            priceMax: formatPriceInput(post.priceMax),
          }}
          initialPhotos={post.images.map((image) => ({
            id: image.id,
            preview: imageUrl(image.url, 'full'),
          }))}
          submitLabel="Salvar alterações"
          submittingLabel="Salvando…"
          failureMessage="Não foi possível salvar. Tente novamente."
          onSubmit={async (data, photos) => {
            await updatePost(request, post.id, data, photos)
            navigate(`/publicacao/${post.id}`, {
              replace: true,
              state: { message: 'Publicação atualizada!' },
            })
          }}
        >
          <button
            type="button"
            onClick={deletion.ask}
            className="mx-auto mt-1 flex items-center gap-2 rounded-lg px-3 py-2 text-sm font-semibold text-red-600 hover:bg-red-50"
          >
            <Icon src={trashIcon} size={18} />
            Excluir publicação
          </button>
        </PostForm>
      )}

      <ConfirmDialog {...deletion.dialog} />
    </PostEditorLayout>
  )
}
