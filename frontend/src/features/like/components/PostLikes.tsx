import { useEffect, useState } from 'react'
import { useAuth } from '../../auth/AuthContext'
import { getLikeStatus } from '../api'
import type { LikeStatus } from '../types'
import { LikeButton } from './LikeButton'

/** Curtidas no detalhe da publicação. Se a consulta falhar, o botão só não aparece. */
export function PostLikes({ postId }: { postId: string }) {
  const { status, request } = useAuth()
  const [likes, setLikes] = useState<LikeStatus | null>(null)

  useEffect(() => {
    if (status === 'loading') return
    let active = true
    getLikeStatus(postId, status === 'authenticated' ? request : null)
      .then((loaded) => active && setLikes(loaded))
      .catch(() => {
        if (active) setLikes(null)
      })
    return () => {
      active = false
    }
  }, [postId, status, request])

  return <div className="mt-3 h-10">{likes && <LikeButton postId={postId} initial={likes} />}</div>
}
