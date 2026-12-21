import { describe, expect, it } from 'vitest'
import { formatWhatsApp, normalizeWhatsApp, whatsAppLink } from './whatsapp'

describe('whatsAppLink (RN21)', () => {
  it('abre a conversa com o número e a mensagem pronta', () => {
    const link = new URL(whatsAppLink('+5551999998888', 'Carlos Reformas'))

    expect(link.origin).toBe('https://wa.me')
    expect(link.pathname).toBe('/5551999998888')
    expect(link.searchParams.get('text')).toBe(
      'Olá, Carlos Reformas! Vi seu trabalho no Servify e gostaria de um orçamento.',
    )
  })

  it('codifica a mensagem para não quebrar a URL', () => {
    const link = whatsAppLink('+5551999998888', 'Ana & Filhos #1')

    expect(link).toContain('text=Ol%C3%A1%2C%20Ana%20%26%20Filhos%20%231!')
    expect(link).not.toContain(' ')
  })
})

describe('normalizeWhatsApp (RN04)', () => {
  it.each(['(51) 99999-8888', '51999998888', '+55 51 99999-8888'])('aceita %s', (input) => {
    expect(normalizeWhatsApp(input)).toBe('+5551999998888')
  })

  it.each(['(51) 3333-4444', '999998888', '(01) 99999-8888'])('recusa %s', (input) => {
    expect(normalizeWhatsApp(input)).toBeNull()
  })
})

describe('formatWhatsApp', () => {
  it('mostra o número como as pessoas escrevem', () => {
    expect(formatWhatsApp('+5551999998888')).toBe('(51) 99999-8888')
    expect(formatWhatsApp(null)).toBe('')
  })
})
