import { describe, expect, it } from 'vitest'
import { dayLabel, mergeMessages } from './messages'
import type { Message } from './types'

const msg = (id: string, createdAt: string): Message => ({ id, body: id, mine: false, createdAt })

describe('mergeMessages', () => {
  it('junta sem repetir e ordena pela hora de envio', () => {
    const current = [msg('a', '2026-12-21T10:00:00Z'), msg('b', '2026-12-21T10:01:00Z')]
    const incoming = [msg('b', '2026-12-21T10:01:00Z'), msg('c', '2026-12-21T10:02:00Z')]

    expect(mergeMessages(current, incoming).map((m) => m.id)).toEqual(['a', 'b', 'c'])
  })

  it('mensagens anteriores entram no começo', () => {
    const current = [msg('c', '2026-12-21T10:02:00Z')]
    const older = [msg('a', '2026-12-20T09:00:00Z')]

    expect(mergeMessages(current, older).map((m) => m.id)).toEqual(['a', 'c'])
  })
})

describe('dayLabel', () => {
  const now = new Date(2026, 11, 21, 15, 0)

  it('usa Hoje e Ontem para os dias mais recentes', () => {
    expect(dayLabel(new Date(2026, 11, 21, 8, 0).toISOString(), now)).toBe('Hoje')
    expect(dayLabel(new Date(2026, 11, 20, 23, 30).toISOString(), now)).toBe('Ontem')
  })

  it('mostra a data para dias mais antigos', () => {
    expect(dayLabel(new Date(2026, 11, 18, 12, 0).toISOString(), now)).toBe('18 de dezembro')
  })
})
