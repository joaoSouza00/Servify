import { useState } from 'react'
import { useNavigate } from 'react-router'
import { errorMessage } from '../../lib/api'
import { useAuth } from '../auth/AuthContext'
import { deletePost } from './api'
import type { Post } from './types'

/** Estado da confirmação de exclusão (tela 13), usado no detalhe e na edição. */
export function useDeletePost(post: Post | null) {
  const { request } = useAuth()
  const navigate = useNavigate()
  const [open, setOpen] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)

  async function confirm() {
    if (!post) return
    setBusy(true)
    setError(null)
    try {
      await deletePost(request, post.id)
      navigate(`/p/${post.provider.slug}`, {
        replace: true,
        state: { message: 'Publicação excluída.' },
      })
    } catch (e) {
      setError(errorMessage(e, 'Não foi possível excluir. Tente novamente.'))
      setBusy(false)
    }
  }

  return {
    ask: () => {
      setError(null)
      setOpen(true)
    },
    dialog: {
      open,
      busy,
      error,
      title: 'Excluir publicação?',
      description:
        'Ela deixará de aparecer no feed e no seu perfil. Essa ação não pode ser desfeita.',
      confirmLabel: 'Excluir',
      onConfirm: confirm,
      onCancel: () => setOpen(false),
    },
  }
}
