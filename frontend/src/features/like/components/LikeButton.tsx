import { useRef, useState } from 'react'
import { useLocation, useNavigate } from 'react-router'
import heartFilledIcon from '../../../assets/icons/heart-filled.svg'
import heartIcon from '../../../assets/icons/heart.svg'
import { Icon } from '../../../components/ui/Icon'
import { useAuth } from '../../auth/AuthContext'
import { setLike } from '../api'
import { likeLabel, toggleLike } from '../like'
import type { LikeStatus } from '../types'

type LikeButtonProps = {
  postId: string
  initial: LikeStatus
}

/** Curtir (US18). Quem não entrou vai para o login e volta para a mesma tela. */
export function LikeButton({ postId, initial }: LikeButtonProps) {
  const { session, request } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [status, setStatus] = useState(initial)
  const saving = useRef(false)

  async function handleClick() {
    if (!session) {
      navigate('/entrar', { state: { from: location.pathname } })
      return
    }
    if (saving.current) return
    saving.current = true
    const previous = status
    const next = toggleLike(previous)
    setStatus(next)
    try {
      setStatus(await setLike(request, postId, next.likedByMe))
    } catch {
      setStatus(previous)
    } finally {
      saving.current = false
    }
  }

  return (
    <button
      type="button"
      onClick={() => void handleClick()}
      aria-label={likeLabel(status)}
      aria-pressed={status.likedByMe}
      className={`focus-visible:outline-brand-700 -ml-2 flex h-10 items-center gap-1.5 rounded-full px-2 text-sm font-semibold hover:bg-slate-100 focus-visible:outline-2 ${
        status.likedByMe ? 'text-red-600' : 'text-slate-700'
      }`}
    >
      <Icon src={status.likedByMe ? heartFilledIcon : heartIcon} size={22} />
      {status.count > 0 && status.count}
    </button>
  )
}
