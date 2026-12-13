import { z } from 'zod'
import { normalizeWhatsApp } from '../../lib/whatsapp'

const optionalText = (max: number, message: string) =>
  z
    .string()
    .trim()
    .max(max, message)
    .transform((value) => value || null)

export const providerProfileSchema = z.object({
  professionalName: z
    .string()
    .trim()
    .min(1, 'Informe o nome profissional.')
    .max(100, 'O nome profissional deve ter no máximo 100 caracteres.'),
  categoryId: z.string().min(1, 'Escolha uma categoria.').transform(Number),
  city: z
    .string()
    .trim()
    .min(1, 'Informe a cidade.')
    .max(100, 'A cidade deve ter no máximo 100 caracteres.'),
  neighborhood: optionalText(100, 'O bairro deve ter no máximo 100 caracteres.'),
  // RN04
  whatsapp: z
    .string()
    .trim()
    .min(1, 'Informe o WhatsApp.')
    .refine(
      (value) => normalizeWhatsApp(value) !== null,
      'WhatsApp inválido. Informe um celular com DDD, ex.: (51) 99999-9999.',
    ),
  bio: optionalText(500, 'A descrição deve ter no máximo 500 caracteres.'),
})

export type ProviderProfileInput = z.input<typeof providerProfileSchema>
export type ProviderProfileData = z.output<typeof providerProfileSchema>
