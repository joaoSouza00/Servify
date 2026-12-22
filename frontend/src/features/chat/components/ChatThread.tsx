import { Fragment, useLayoutEffect, useRef, type ReactNode } from 'react'
import { Link, useNavigate } from 'react-router'
import backIcon from '../../../assets/icons/back.svg'
import { Avatar } from '../../../components/ui/Avatar'
import { Icon } from '../../../components/ui/Icon'
import { dayLabel, formatTime } from '../messages'
import type { Message, Participant } from '../types'

type ChatThreadProps = {
  other: Participant | null
  messages: Message[]
  hasMore: boolean
  loadingMore?: boolean
  onLoadMore?: () => void
  empty?: ReactNode
  error?: string | null
  footer: ReactNode
}

/** Tela da conversa: cabeçalho com a outra pessoa, mensagens e o campo de envio. */
export function ChatThread({
  other,
  messages,
  hasMore,
  loadingMore = false,
  onLoadMore,
  empty,
  error,
  footer,
}: ChatThreadProps) {
  const navigate = useNavigate()
  const list = useRef<HTMLDivElement>(null)
  const previous = useRef({ first: '', last: '', height: 0 })

  // Mensagem nova no fim: desce até ela. Mensagens antigas no começo: mantém o que estava na tela.
  useLayoutEffect(() => {
    const node = list.current
    if (!node) return
    const first = messages[0]?.id ?? ''
    const last = messages.at(-1)?.id ?? ''
    const before = previous.current
    if (first !== before.first && last === before.last && before.height > 0) {
      node.scrollTop += node.scrollHeight - before.height
    } else if (last !== before.last) {
      node.scrollTop = node.scrollHeight
    }
    previous.current = { first, last, height: node.scrollHeight }
  }, [messages])

  const name = other?.name ?? ''

  return (
    <div className="flex h-svh flex-col overflow-hidden sm:h-[min(760px,85svh)] sm:rounded-3xl">
      <header className="flex h-16 shrink-0 items-center gap-3 border-b border-slate-200 px-4">
        <button
          type="button"
          onClick={() => navigate('/mensagens')}
          aria-label="Voltar para as conversas"
          className="focus-visible:outline-brand-700 -m-2 rounded-full p-2 text-slate-700 hover:bg-slate-100 focus-visible:outline-2"
        >
          <Icon src={backIcon} size={24} />
        </button>
        {other && (
          <>
            <Avatar src={other.avatarUrl} name={name} className="size-10" />
            {other.slug ? (
              <Link
                to={`/p/${other.slug}`}
                className="truncate font-semibold text-slate-900 hover:underline"
              >
                {name}
              </Link>
            ) : (
              <span className="truncate font-semibold text-slate-900">{name}</span>
            )}
          </>
        )}
      </header>

      <div ref={list} className="flex-1 overflow-y-auto bg-slate-50 px-4 py-3" aria-live="polite">
        {hasMore && (
          <div className="mb-3 flex justify-center">
            <button
              type="button"
              onClick={onLoadMore}
              disabled={loadingMore}
              className="text-brand-700 rounded-full px-3 py-1 text-xs font-semibold hover:underline disabled:opacity-60"
            >
              {loadingMore ? 'Carregando…' : 'Ver mensagens anteriores'}
            </button>
          </div>
        )}
        {messages.length === 0 && empty}
        <ol className="flex flex-col gap-1.5">
          {messages.map((message, index) => {
            const label = dayLabel(message.createdAt)
            const showDay = index === 0 || dayLabel(messages[index - 1].createdAt) !== label
            return (
              <Fragment key={message.id}>
                {showDay && (
                  <li className="my-2 self-center rounded-full bg-white px-3 py-1 text-[11px] font-medium text-slate-500 shadow-xs">
                    {label}
                  </li>
                )}
                <li
                  className={`flex max-w-[80%] flex-col rounded-2xl px-3.5 py-2 text-sm leading-5 ${
                    message.mine
                      ? 'bg-brand-700 self-end rounded-br-md text-white'
                      : 'self-start rounded-bl-md bg-white text-slate-900 shadow-xs'
                  }`}
                >
                  <span className="[overflow-wrap:anywhere] whitespace-pre-line">
                    {message.body}
                  </span>
                  <time
                    dateTime={message.createdAt}
                    className={`mt-0.5 self-end text-[10px] ${message.mine ? 'text-white/70' : 'text-slate-400'}`}
                  >
                    {formatTime(message.createdAt)}
                  </time>
                </li>
              </Fragment>
            )
          })}
        </ol>
      </div>

      {error && (
        <p role="alert" className="bg-red-50 px-4 py-2 text-xs text-red-700">
          {error}
        </p>
      )}
      {footer}
    </div>
  )
}
