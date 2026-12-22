import type { Message } from './types'

/** Junta mensagens já carregadas com as que chegaram, sem repetir e em ordem de envio. */
export function mergeMessages(current: Message[], incoming: Message[]): Message[] {
  const byId = new Map(current.map((m) => [m.id, m]))
  for (const message of incoming) byId.set(message.id, message)
  return [...byId.values()].sort(
    (a, b) => a.createdAt.localeCompare(b.createdAt) || a.id.localeCompare(b.id),
  )
}

const time = new Intl.DateTimeFormat('pt-BR', { hour: '2-digit', minute: '2-digit' })
const day = new Intl.DateTimeFormat('pt-BR', { day: 'numeric', month: 'long' })

const startOfDay = (date: Date) =>
  new Date(date.getFullYear(), date.getMonth(), date.getDate()).getTime()

/** "14:05" */
export function formatTime(iso: string): string {
  return time.format(new Date(iso))
}

/** Separador entre dias da conversa: "Hoje", "Ontem" ou "18 de dezembro". */
export function dayLabel(iso: string, now: Date = new Date()): string {
  const diff = Math.round((startOfDay(now) - startOfDay(new Date(iso))) / 86_400_000)
  if (diff === 0) return 'Hoje'
  if (diff === 1) return 'Ontem'
  return day.format(new Date(iso))
}
