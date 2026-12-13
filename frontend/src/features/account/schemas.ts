import { z } from 'zod'
import { passwordRule } from '../auth/schemas'

export const accountSchema = z.object({
  name: z
    .string()
    .trim()
    .min(1, 'Informe o nome.')
    .max(100, 'O nome deve ter no máximo 100 caracteres.'),
  email: z
    .string()
    .trim()
    .min(1, 'Informe o e-mail.')
    .max(254, 'O e-mail deve ter no máximo 254 caracteres.')
    .pipe(z.email('E-mail inválido.')),
})

export type AccountInput = z.input<typeof accountSchema>
export type AccountData = z.output<typeof accountSchema>

export const passwordSchema = z
  .object({
    currentPassword: z.string().min(1, 'Informe a senha atual.'),
    newPassword: passwordRule,
    confirmPassword: z.string().min(1, 'Repita a nova senha.'),
  })
  .refine((data) => data.newPassword === data.confirmPassword, {
    message: 'As senhas não conferem.',
    path: ['confirmPassword'],
  })

export type PasswordInput = z.input<typeof passwordSchema>
export type PasswordData = z.output<typeof passwordSchema>
