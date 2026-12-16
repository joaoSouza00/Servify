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
