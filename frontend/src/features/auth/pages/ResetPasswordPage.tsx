import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { Link, useNavigate, useSearchParams } from 'react-router'
import lockIcon from '../../../assets/icons/lock.svg'
import { Alert } from '../../../components/ui/Alert'
import { Button } from '../../../components/ui/Button'
import { TextField } from '../../../components/ui/TextField'
import { TopBar } from '../../../components/ui/TopBar'
import { ApiError, errorMessage } from '../../../lib/api'
import { applyFieldErrors } from '../../../lib/forms'
import { resetPassword } from '../api'
import { resetPasswordSchema, type ResetPasswordData, type ResetPasswordInput } from '../schemas'

/** US15 — Criar a nova senha a partir do link recebido por e-mail. */
export function ResetPasswordPage() {
  const navigate = useNavigate()
  const [params] = useSearchParams()
  const token = params.get('token')
  const [linkInvalid, setLinkInvalid] = useState(!token)
  const [formError, setFormError] = useState<string | null>(null)

  const {
    register,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<ResetPasswordInput, unknown, ResetPasswordData>({
    resolver: zodResolver(resetPasswordSchema),
    mode: 'onTouched',
  })

  async function onSubmit(data: ResetPasswordData) {
    setFormError(null)
    try {
      await resetPassword(token ?? '', data.newPassword)
      navigate('/entrar', {
        replace: true,
        state: { message: 'Senha redefinida. Entre com a nova senha.' },
      })
    } catch (error) {
      if (applyFieldErrors(error, setError, ['newPassword'])) return
      if (error instanceof ApiError && error.status === 400) {
        setLinkInvalid(true)
        return
      }
      setFormError(errorMessage(error, 'Não foi possível redefinir a senha. Tente novamente.'))
    }
  }

  if (linkInvalid) {
    return (
      <>
        <TopBar title="Redefinir senha" backTo="/entrar" />
        <div className="flex flex-1 flex-col gap-4 px-6 pt-4 pb-6">
          <h2 className="text-xl font-bold text-slate-900">Link inválido ou expirado</h2>
          <p className="text-sm text-slate-600">
            O link vale por 30 minutos e só pode ser usado uma vez. Peça um novo para continuar.
          </p>
          <Link
            to="/recuperar-senha"
            className="bg-brand-700 hover:bg-brand-800 focus-visible:outline-brand-700 flex h-12 items-center justify-center rounded-xl px-6 text-sm font-semibold text-white focus-visible:outline-2 focus-visible:outline-offset-2"
          >
            Pedir novo link
          </Link>
        </div>
      </>
    )
  }

  return (
    <>
      <TopBar title="Redefinir senha" backTo="/entrar" />
      <form
        noValidate
        onSubmit={handleSubmit(onSubmit)}
        className="flex flex-1 flex-col gap-4 px-6 pt-4 pb-6"
      >
        <p className="text-sm text-slate-600">
          Crie uma nova senha. Por segurança, você vai sair de todos os dispositivos.
        </p>
        {formError && <Alert tone="error">{formError}</Alert>}
        <TextField
          label="Nova senha"
          icon={lockIcon}
          type="password"
          autoComplete="new-password"
          hint="Mínimo de 8 caracteres, com letras e números."
          error={errors.newPassword?.message}
          {...register('newPassword')}
        />
        <TextField
          label="Repita a nova senha"
          icon={lockIcon}
          type="password"
          autoComplete="new-password"
          error={errors.confirmPassword?.message}
          {...register('confirmPassword')}
        />
        <Button type="submit" loading={isSubmitting}>
          {isSubmitting ? 'Salvando…' : 'Salvar nova senha'}
        </Button>
      </form>
    </>
  )
}
