import { useEffect, useState } from 'react'
import { useParams } from 'react-router'
import { ApiError, errorMessage } from '../../../lib/api'
import { useAuth } from '../../auth/AuthContext'
import { getConversation, getMessages, markConversationRead, sendMessage } from '../api'
import { ChatStatus } from '../components/ChatStatus'
import { ChatThread } from '../components/ChatThread'
import { Composer } from '../components/Composer'
import { mergeMessages } from '../messages'
import type { Conversation, Message } from '../types'
import { refreshUnread } from '../unread'

/** Enquanto a conversa está aberta, as mensagens novas são buscadas a cada 5 segundos. */
const POLL_MS = 5_000

type Status = 'loading' | 'ready' | 'not-found' | 'error'

/** US16 — Conversa. */
export function ConversationPage() {
  const { id = '' } = useParams()
  const { request } = useAuth()
  const [status, setStatus] = useState<Status>('loading')
  const [conversation, setConversation] = useState<Conversation | null>(null)
  const [messages, setMessages] = useState<Message[]>([])
  const [hasMore, setHasMore] = useState(false)
  const [loadingMore, setLoadingMore] = useState(false)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let active = true
    Promise.all([getConversation(request, id), getMessages(request, id)])
      .then(([loaded, page]) => {
        if (!active) return
        setConversation(loaded)
        setMessages(page.messages)
        setHasMore(page.hasMore)
        setStatus('ready')
      })
      .catch((cause) => {
        if (!active) return
        setStatus(cause instanceof ApiError && cause.status === 404 ? 'not-found' : 'error')
      })
    return () => {
      active = false
    }
  }, [id, request])

  useEffect(() => {
    if (status !== 'ready') return
    const timer = setInterval(() => {
      if (document.hidden) return
      getMessages(request, id)
        .then((page) => setMessages((current) => mergeMessages(current, page.messages)))
        .catch(() => {})
    }, POLL_MS)
    return () => clearInterval(timer)
  }, [status, id, request])

  const lastIncoming = messages.findLast((message) => !message.mine)?.id
  useEffect(() => {
    if (!lastIncoming) return
    markConversationRead(request, id)
      .then(refreshUnread)
      .catch(() => {})
  }, [lastIncoming, id, request])

  async function send(body: string) {
    setError(null)
    try {
      const message = await sendMessage(request, id, body)
      setMessages((current) => mergeMessages(current, [message]))
      return true
    } catch (cause) {
      setError(errorMessage(cause, 'Não foi possível enviar a mensagem. Tente novamente.'))
      return false
    }
  }

  async function loadMore() {
    if (messages.length === 0) return
    setLoadingMore(true)
    try {
      const page = await getMessages(request, id, messages[0].createdAt)
      setMessages((current) => mergeMessages(current, page.messages))
      setHasMore(page.hasMore)
    } catch (cause) {
      setError(errorMessage(cause, 'Não foi possível carregar as mensagens anteriores.'))
    } finally {
      setLoadingMore(false)
    }
  }

  if (status === 'not-found') {
    return (
      <ChatStatus
        title="Conversa não encontrada"
        description="Ela pode ter sido apagada ou não ser sua."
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

  const removed = conversation?.other.removed ?? false

  return (
    <ChatThread
      other={conversation?.other ?? null}
      messages={messages}
      hasMore={hasMore}
      loadingMore={loadingMore}
      onLoadMore={loadMore}
      error={error}
      empty={
        status === 'loading' && (
          <p className="mt-8 text-center text-sm text-slate-500">Carregando…</p>
        )
      }
      footer={
        removed ? (
          <p className="border-t border-slate-200 px-4 py-4 text-center text-sm text-slate-500">
            Esta pessoa excluiu a conta e não recebe mais mensagens.
          </p>
        ) : (
          status === 'ready' && <Composer onSend={send} />
        )
      }
    />
  )
}
