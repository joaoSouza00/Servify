import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { Link } from 'react-router'
import mailIcon from '../../../assets/icons/mail.svg'
import { Alert } from '../../../components/ui/Alert'
import { Button } from '../../../components/ui/Button'
import { TextField } from '../../../components/ui/TextField'
import { TopBar } from '../../../components/ui/TopBar'
import { errorMessage } from '../../../lib/api'
import { requestPasswordReset } from '../api'
import { forgotPasswordSchema, type ForgotPasswordData, type ForgotPasswordInput } from '../schemas'

/** US15 — Pedir o link de redefinição de senha. */
export function ForgotPasswordPage() {
  const [sentTo, setSentTo] = useState<string | null>(null)
  const [formError, setFormError] = useState<string | null>(null)

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<ForgotPasswordInput, unknown, ForgotPasswordData>({
    resolver: zodResolver(forgotPasswordSchema),
    mode: 'onTouched',
  })

  async function onSubmit(data: ForgotPasswordData) {
    setFormError(null)
    try {
      await requestPasswordReset(data)
      setSentTo(data.email)
    } catch (error) {
      setFormError(errorMessage(error, 'Não foi possível enviar o link. Tente novamente.'))
    }
  }

  return (
    <>
      <TopBar title="Recuperar senha" backTo="/entrar" />
      {sentTo ? (
        <div className="flex flex-1 flex-col gap-4 px-6 pt-4 pb-6">
          <h2 className="text-xl font-bold text-slate-900">Confira seu e-mail</h2>
          <p className="text-sm text-slate-600">
            Se existir uma conta com <strong className="text-slate-900">{sentTo}</strong>, você vai
            receber um link para criar uma nova senha. O link vale por 30 minutos.
          </p>
          <p className="text-sm text-slate-500">Não chegou? Olhe a caixa de spam.</p>
          <Link
            to="/entrar"
            className="text-brand-700 mt-2 text-center text-sm font-semibold hover:underline"
          >
            Voltar para o login
          </Link>
        </div>
      ) : (
        <form
          noValidate
          onSubmit={handleSubmit(onSubmit)}
          className="flex flex-1 flex-col gap-4 px-6 pt-4 pb-6"
        >
          <p className="text-sm text-slate-600">
            Informe o e-mail da sua conta. Vamos enviar um link para você criar uma nova senha.
          </p>
          {formError && <Alert tone="error">{formError}</Alert>}
          <TextField
            label="E-mail"
            icon={mailIcon}
            type="email"
            placeholder="joao@email.com"
            autoComplete="email"
            inputMode="email"
            error={errors.email?.message}
            {...register('email')}
          />
          <Button type="submit" loading={isSubmitting}>
            {isSubmitting ? 'Enviando…' : 'Enviar link'}
          </Button>
        </form>
      )}
    </>
  )
}
