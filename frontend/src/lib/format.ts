const currency = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
  minimumFractionDigits: 0,
  maximumFractionDigits: 2,
})

/** RN10: sem preço, exibe "Sob consulta". */
export function formatPriceRange(min: number | null, max: number | null): string {
  if (min !== null && max !== null) {
    return min === max ? currency.format(min) : `${currency.format(min)} – ${currency.format(max)}`
  }
  if (min !== null) return `A partir de ${currency.format(min)}`
  if (max !== null) return `Até ${currency.format(max)}`
  return 'Sob consulta'
}

const longDate = new Intl.DateTimeFormat('pt-BR', {
  day: 'numeric',
  month: 'short',
  year: 'numeric',
})

/** "2026-10-12T…" → "12 de out. de 2026" */
export function formatDate(iso: string): string {
  return longDate.format(new Date(iso))
}

const plainNumber = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 2 })

/** Valor para o campo de preço do formulário: 1200.5 → "1.200,5". */
export function formatPriceInput(value: number | null): string {
  return value === null ? '' : plainNumber.format(value)
}

const relative = new Intl.RelativeTimeFormat('pt-BR', { numeric: 'auto' })

const STEPS: [Intl.RelativeTimeFormatUnit, number][] = [
  ['minute', 60],
  ['hour', 60],
  ['day', 24],
  ['week', 7],
  ['month', 30 / 7],
  ['year', 12],
]

/** "há 2 dias", "ontem", "há 3 semanas". Abaixo de um minuto, "agora". */
export function formatRelative(iso: string, now: Date = new Date()): string {
  let value = (new Date(iso).getTime() - now.getTime()) / 1000 / 60
  if (Math.abs(value) < 1) return 'agora'
  for (let i = 0; i < STEPS.length; i++) {
    const [unit] = STEPS[i]
    const next = STEPS[i + 1]
    if (!next || Math.abs(value) < next[1]) return relative.format(Math.round(value), unit)
    value /= next[1]
  }
  return relative.format(Math.round(value), 'year')
}
