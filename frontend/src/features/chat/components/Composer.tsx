import { useState, type FormEvent, type KeyboardEvent } from 'react'
import sendIcon from '../../../assets/icons/send.svg'
import { Icon } from '../../../components/ui/Icon'

const MAX_LENGTH = 1000

type ComposerProps = {
  onSend: (body: string) => Promise<boolean>
  placeholder?: string
}

/** Campo de mensagem. Enter envia; Shift+Enter quebra a linha. */
export function Composer({ onSend, placeholder = 'Escreva uma mensagem' }: ComposerProps) {
  const [text, setText] = useState('')
  const [sending, setSending] = useState(false)
  const body = text.trim()

  async function submit(event?: FormEvent) {
    event?.preventDefault()
    if (!body || sending) return
    setSending(true)
    if (await onSend(body)) setText('')
    setSending(false)
  }

  function handleKeyDown(event: KeyboardEvent<HTMLTextAreaElement>) {
    if (event.key === 'Enter' && !event.shiftKey && !event.nativeEvent.isComposing) {
      event.preventDefault()
      void submit()
    }
  }

  return (
    <form
      onSubmit={submit}
      className="flex items-end gap-2 border-t border-slate-200 bg-white px-3 pt-3 pb-[max(12px,env(safe-area-inset-bottom))]"
    >
      <label className="sr-only" htmlFor="chat-message">
        Mensagem
      </label>
      <textarea
        id="chat-message"
        rows={1}
        maxLength={MAX_LENGTH}
        value={text}
        onChange={(event) => setText(event.target.value)}
        onKeyDown={handleKeyDown}
        placeholder={placeholder}
        className="focus:border-brand-700 [field-sizing:content] max-h-32 min-h-11 flex-1 resize-none rounded-2xl border border-slate-200 bg-slate-50 px-4 py-2.5 text-sm text-slate-900 outline-none placeholder:text-slate-500"
      />
      <button
        type="submit"
        disabled={!body || sending}
        aria-label="Enviar mensagem"
        className="bg-brand-700 hover:bg-brand-800 focus-visible:outline-brand-700 flex size-11 shrink-0 items-center justify-center rounded-full text-white focus-visible:outline-2 focus-visible:outline-offset-2 disabled:opacity-50"
      >
        <Icon src={sendIcon} size={20} />
      </button>
    </form>
  )
}
