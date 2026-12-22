import { z } from 'zod'

/** RN02 */
export const passwordRule = z
  .string()
  .min(1, 'Informe a senha.')
  .min(8, 'A senha deve ter entre 8 e 72 caracteres.')
  .max(72, 'A senha deve ter entre 8 e 72 caracteres.')
  .regex(/^(?=.*\p{L})(?=.*\d)/u, 'A senha deve conter pelo menos uma letra e um número.')

/**
 * Mesmas regras do backend (RegisterRequest). A validação aqui é só para
 * dar retorno rápido ao usuário; quem decide é sempre a API (RNF03).
 */
export const signupSchema = z.object({
  role: z.enum(['CLIENT', 'PROVIDER'], { error: 'Escolha como você quer usar o Servify.' }),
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
  password: passwordRule,
})

export type SignupInput = z.input<typeof signupSchema>
export type SignupData = z.output<typeof signupSchema>

export const loginSchema = z.object({
  email: z.string().trim().min(1, 'Informe o e-mail.').pipe(z.email('E-mail inválido.')),
  password: z.string().min(1, 'Informe a senha.'),
})

export type LoginInput = z.input<typeof loginSchema>
export type LoginData = z.output<typeof loginSchema>

export const forgotPasswordSchema = z.object({
  email: z.string().trim().min(1, 'Informe o e-mail.').pipe(z.email('E-mail inválido.')),
})

export type ForgotPasswordInput = z.input<typeof forgotPasswordSchema>
export type ForgotPasswordData = z.output<typeof forgotPasswordSchema>

export const resetPasswordSchema = z
  .object({
    newPassword: passwordRule,
    confirmPassword: z.string().min(1, 'Repita a nova senha.'),
  })
  .refine((data) => data.newPassword === data.confirmPassword, {
    message: 'As senhas não conferem.',
    path: ['confirmPassword'],
  })

export type ResetPasswordInput = z.input<typeof resetPasswordSchema>
export type ResetPasswordData = z.output<typeof resetPasswordSchema>
