import { z } from 'zod'

/** Aceita "800", "1.200" ou "1.200,50" (com ou sem "R$"). */
export function parsePrice(value: string): number | null {
  const normalized = value
    .replace(/R\$\s?/, '')
    .replace(/\./g, '')
    .replace(',', '.')
    .trim()
  return /^\d{1,8}(\.\d{1,2})?$/.test(normalized) ? Number(normalized) : null
}

const price = z
  .string()
  .trim()
  .transform((value, ctx) => {
    if (!value) return null
    const parsed = parsePrice(value)
    if (parsed === null) {
      ctx.addIssue({ code: 'custom', message: 'Preço inválido. Ex.: 800 ou 1.200,50' })
      return z.NEVER
    }
    return parsed
  })

export const postSchema = z
  .object({
    description: z
      .string()
      .trim()
      .min(10, 'A descrição deve ter entre 10 e 1.000 caracteres.')
      .max(1000, 'A descrição deve ter entre 10 e 1.000 caracteres.'),
    categoryId: z.string().min(1, 'Escolha uma categoria.'),
    priceMin: price,
    priceMax: price,
  })
  // RN10
  .refine((d) => d.priceMin === null || d.priceMax === null || d.priceMin <= d.priceMax, {
    message: 'O preço máximo deve ser maior ou igual ao mínimo.',
    path: ['priceMax'],
  })

export type PostInput = z.input<typeof postSchema>
export type PostData = z.output<typeof postSchema>
