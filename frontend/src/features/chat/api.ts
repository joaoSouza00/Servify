import type { AuthorizedRequest, Page } from '../../lib/api'
import type { Conversation, ConversationSummary, Message, MessagesPage } from './types'

/** US16 — POST /api/conversations: primeira mensagem do cliente para o prestador. */
export function startConversation(request: AuthorizedRequest, providerSlug: string, body: string) {
  return request<{ id: string }>('POST', '/conversations', { providerSlug, body })
}

export function findConversationWith(request: AuthorizedRequest, providerSlug: string) {
  return request<{ id: string }>('GET', `/conversations/with/${encodeURIComponent(providerSlug)}`)
}

export function getConversations(request: AuthorizedRequest, page: number) {
  return request<Page<ConversationSummary>>('GET', `/conversations?page=${page}&size=20`)
}

export function getConversation(request: AuthorizedRequest, id: string) {
  return request<Conversation>('GET', `/conversations/${id}`)
}

export function getMessages(request: AuthorizedRequest, id: string, before?: string) {
  const query = before ? `&before=${encodeURIComponent(before)}` : ''
  return request<MessagesPage>('GET', `/conversations/${id}/messages?size=30${query}`)
}

export function sendMessage(request: AuthorizedRequest, id: string, body: string) {
  return request<Message>('POST', `/conversations/${id}/messages`, { body })
}

export function markConversationRead(request: AuthorizedRequest, id: string) {
  return request<void>('PUT', `/conversations/${id}/read`)
}

export function getUnreadCount(request: AuthorizedRequest) {
  return request<{ count: number }>('GET', '/conversations/unread-count')
}
