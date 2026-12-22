/** US16 — quem está do outro lado da conversa. `slug` só vem para prestador com perfil ativo. */
export type Participant = {
  name: string
  avatarUrl: string | null
  slug: string | null
  removed: boolean
}

export type ConversationSummary = {
  id: string
  other: Participant
  lastMessage: string
  lastMessageMine: boolean
  lastMessageAt: string
  unreadCount: number
}

export type Conversation = {
  id: string
  other: Participant
}

export type Message = {
  id: string
  body: string
  mine: boolean
  createdAt: string
}

export type MessagesPage = {
  messages: Message[]
  hasMore: boolean
}
