import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router'
import { ApiError, errorMessage } from '../../../lib/api'
import { useAuth } from '../../auth/AuthContext'
import { getPublicProfile } from '../../provider/api'
import type { PublicProfile } from '../../provider/types'
import { findConversationWith, startConversation } from '../api'
import { ChatStatus } from '../components/ChatStatus'
import { ChatThread } from '../components/ChatThread'
import { Composer } from '../components/Composer'
import { refreshUnread } from '../unread'

type Status = 'loading' | 'ready' | 'not-found' | 'error'

/**
 * US16 — Primeira mensagem para um prestador. Se a conversa já existe, abre ela;
 * senão, a conversa só é criada quando a primeira mensagem é enviada.
 */
export function NewConversationPage() {
  const { slug = '' } = useParams()
  const navigate = useNavigate()
  const { request } = useAuth()
  const [status, setStatus] = useState<Status>('loading')
  const [profile, setProfile] = useState<PublicProfile | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let active = true
    async function load() {
      try {
        const existing = await findConversationWith(request, slug)
        if (active) navigate(`/mensagens/${existing.id}`, { replace: true })
        return
      } catch (cause) {
        if (!(cause instanceof ApiError && cause.status === 404)) throw cause
      }
      const loaded = await getPublicProfile(slug)
      if (!active) return
      setProfile(loaded)
      setStatus('ready')
    }
    load().catch((cause) => {
      if (active)
        setStatus(cause instanceof ApiError && cause.status === 404 ? 'not-found' : 'error')
    })
    return () => {
      active = false
    }
  }, [slug, request, navigate])

  async function send(body: string) {
    setError(null)
    try {
      const { id } = await startConversation(request, slug, body)
      void refreshUnread()
      navigate(`/mensagens/${id}`, { replace: true })
      return true
    } catch (cause) {
      setError(errorMessage(cause, 'Não foi possível enviar a mensagem. Tente novamente.'))
      return false
    }
  }

  if (status === 'not-found') {
    return (
      <ChatStatus
        title="Perfil não encontrado"
        description="O link pode estar errado ou o perfil saiu do ar."
      />
    )
  }
  if (status === 'error') {
    return (
      <ChatStatus
        title="Não foi possível abrir a conversa"
        description="Verifique sua conexão e tente de novo."
      />
    )
  }

  const name = profile?.professionalName ?? ''

  return (
    <ChatThread
      other={
        profile && {
          name,
          avatarUrl: profile.avatarUrl,
          slug: profile.slug,
          removed: false,
        }
      }
      messages={[]}
      hasMore={false}
      error={error}
      empty={
        <div className="mx-auto mt-10 max-w-xs text-center text-sm text-slate-500">
          {status === 'loading' ? (
            'Carregando…'
          ) : (
            <>
              <p className="font-semibold text-slate-900">Mande a primeira mensagem para {name}</p>
              <p className="mt-1">Conte o que você precisa, o bairro e quando seria o serviço.</p>
            </>
          )}
        </div>
      }
      footer={
        status === 'ready' && (
          <Composer onSend={send} placeholder="Olá! Gostaria de um orçamento para…" />
        )
      }
    />
  )
}
