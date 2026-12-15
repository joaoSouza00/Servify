const E164_BR_MOBILE = /^\+55[1-9]{2}9\d{8}$/

/** Mesma regra do backend (RN04): "(51) 99999-8888" → "+5551999998888". */
export function normalizeWhatsApp(input: string): string | null {
  let digits = input.replace(/\D/g, '')
  if (digits.length === 11) digits = `55${digits}`
  const number = `+${digits}`
  return E164_BR_MOBILE.test(number) ? number : null
}

/** "+5551999998888" → "(51) 99999-8888" */
export function formatWhatsApp(e164: string | null): string {
  if (!e164) return ''
  const match = /^\+55(\d{2})(\d{5})(\d{4})$/.exec(e164)
  return match ? `(${match[1]}) ${match[2]}-${match[3]}` : e164
}

/** RN21: link do WhatsApp com a mensagem pré-formatada, codificada para URL. */
export function whatsAppLink(e164: string, professionalName: string): string {
  const message = `Olá, ${professionalName}! Vi seu trabalho no Servify e gostaria de um orçamento.`
  return `https://wa.me/${e164.replace(/\D/g, '')}?text=${encodeURIComponent(message)}`
}
