import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { useNavigate } from 'react-router'
import lockIcon from '../../../assets/icons/lock.svg'
import { Alert } from '../../../components/ui/Alert'
import { Button } from '../../../components/ui/Button'
import { TextField } from '../../../components/ui/TextField'
import { TopBar } from '../../../components/ui/TopBar'
import { errorMessage } from '../../../lib/api'
import { applyFieldErrors } from '../../../lib/forms'
import { useAuth } from '../../auth/AuthContext'
import { changePassword } from '../api'
import { passwordSchema, type PasswordData, type PasswordInput } from '../schemas'

/** US04 — Alterar senha (a senha atual é obrigatória). */
export function ChangePasswordPage() {
  const navigate = useNavigate()
  const { request, signIn } = useAuth()
  const [formError, setFormError] = useState<string | null>(null)

  const {
    register,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<PasswordInput, unknown, PasswordData>({
    resolver: zodResolver(passwordSchema),
    mode: 'onTouched',
  })

  async function onSubmit(data: PasswordData) {
    setFormError(null)
    try {
      signIn(await changePassword(request, data))
      navigate('/conta', {
        replace: true,
        state: { message: 'Senha alterada. As sessões em outros dispositivos foram encerradas.' },
      })
    } catch (error) {
      if (!applyFieldErrors(error, setError, ['currentPassword', 'newPassword'])) {
        setFormError(errorMessage(error, 'Não foi possível alterar a senha. Tente novamente.'))
      }
    }
  }

  return (
    <>
      <TopBar title="Alterar senha" backTo="/conta" />
      <form
        noValidate
        onSubmit={handleSubmit(onSubmit)}
        className="flex flex-1 flex-col gap-4 px-6 pt-4 pb-6"
      >
        {formError && <Alert tone="error">{formError}</Alert>}
        <TextField
          label="Senha atual"
          icon={lockIcon}
          type="password"
          autoComplete="current-password"
          error={errors.currentPassword?.message}
          {...register('currentPassword')}
        />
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
          {isSubmitting ? 'Alterando…' : 'Alterar senha'}
        </Button>
      </form>
    </>
  )
}
