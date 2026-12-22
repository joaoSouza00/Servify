import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import messageIcon from '../../../assets/icons/message.svg'
import { Avatar } from '../../../components/ui/Avatar'
import { Icon } from '../../../components/ui/Icon'
import { TopBar } from '../../../components/ui/TopBar'
import { errorMessage } from '../../../lib/api'
import { formatRelative } from '../../../lib/format'
import { useAuth } from '../../auth/AuthContext'
import { getConversations } from '../api'
import type { ConversationSummary } from '../types'

const REFRESH_MS = 15_000

const byLatest = (a: ConversationSummary, b: ConversationSummary) =>
  b.lastMessageAt.localeCompare(a.lastMessageAt)

function merge(current: ConversationSummary[], incoming: ConversationSummary[]) {
  const byId = new Map(current.map((c) => [c.id, c]))
  for (const conversation of incoming) byId.set(conversation.id, conversation)
  return [...byId.values()].sort(byLatest)
}

/** US16 — Lista de conversas, da mais recente para a mais antiga. */
export function ConversationsPage() {
  const { request, session } = useAuth()
  const [conversations, setConversations] = useState<ConversationSummary[] | null>(null)
  const [nextPage, setNextPage] = useState<number | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let active = true
    const load = () =>
      getConversations(request, 0).then((page) => {
        if (!active) return
        setConversations((current) => merge(current ?? [], page.content))
        setNextPage((current) => current ?? (page.last ? null : 1))
      })
    load().catch((cause) => {
      if (active) setError(errorMessage(cause, 'Não foi possível carregar as conversas.'))
    })
    const timer = setInterval(() => {
      if (!document.hidden) load().catch(() => {})
    }, REFRESH_MS)
    return () => {
      active = false
      clearInterval(timer)
    }
  }, [request])

  async function loadMore() {
    if (nextPage === null) return
    try {
      const page = await getConversations(request, nextPage)
      setConversations((current) => merge(current ?? [], page.content))
      setNextPage(page.last ? null : page.page + 1)
    } catch (cause) {
      setError(errorMessage(cause, 'Não foi possível carregar mais conversas.'))
    }
  }

  const isClient = session?.user.role === 'CLIENT'

  return (
    <>
      <TopBar title="Mensagens" backTo="/" />
      {error && <p className="mx-4 rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700">{error}</p>}
      {conversations === null && !error && (
        <p className="px-6 pt-4 text-sm text-slate-500">Carregando…</p>
      )}
      {conversations?.length === 0 && (
        <div className="flex flex-1 flex-col items-center justify-center gap-3 px-8 pb-16 text-center">
          <span className="flex size-14 items-center justify-center rounded-full bg-slate-100 text-slate-500">
            <Icon src={messageIcon} size={28} />
          </span>
          <h2 className="text-base font-semibold text-slate-900">Nenhuma conversa ainda</h2>
          <p className="text-sm text-slate-500">
            {isClient
              ? 'Encontre um profissional e mande uma mensagem pelo perfil dele.'
              : 'Quando um cliente mandar uma mensagem, ela aparece aqui.'}
          </p>
          {isClient && (
            <Link
              to="/buscar"
              className="bg-brand-700 hover:bg-brand-800 mt-1 rounded-xl px-5 py-2.5 text-sm font-semibold text-white"
            >
              Buscar profissionais
            </Link>
          )}
        </div>
      )}
      {conversations && conversations.length > 0 && (
        <ul className="flex flex-col pb-6">
          {conversations.map((conversation) => {
            const unread = conversation.unreadCount > 0
            return (
              <li key={conversation.id}>
                <Link
                  to={`/mensagens/${conversation.id}`}
                  className="focus-visible:outline-brand-700 flex items-center gap-3 px-4 py-3 hover:bg-slate-50 focus-visible:outline-2 focus-visible:-outline-offset-2"
                >
                  <Avatar
                    src={conversation.other.avatarUrl}
                    name={conversation.other.name}
                    className="size-12"
                    iconSize={24}
                  />
                  <span className="flex min-w-0 flex-1 flex-col gap-0.5">
                    <span className="flex items-baseline justify-between gap-2">
                      <span className="truncate font-semibold text-slate-900">
                        {conversation.other.name}
                      </span>
                      <span className="shrink-0 text-xs text-slate-500">
                        {formatRelative(conversation.lastMessageAt)}
                      </span>
                    </span>
                    <span className="flex items-center gap-2">
                      <span
                        className={`truncate text-sm ${unread ? 'font-semibold text-slate-900' : 'text-slate-500'}`}
                      >
                        {conversation.lastMessageMine && 'Você: '}
                        {conversation.lastMessage}
                      </span>
                      {unread && (
                        <span className="bg-brand-700 ml-auto flex h-5 min-w-5 shrink-0 items-center justify-center rounded-full px-1.5 text-[11px] font-semibold text-white">
                          <span className="sr-only">Não lidas: </span>
                          {conversation.unreadCount}
                        </span>
                      )}
                    </span>
                  </span>
                </Link>
              </li>
            )
          })}
          {nextPage !== null && (
            <li className="flex justify-center pt-2">
              <button
                type="button"
                onClick={loadMore}
                className="text-brand-700 text-sm font-semibold hover:underline"
              >
                Ver mais conversas
              </button>
            </li>
          )}
        </ul>
      )}
    </>
  )
}
