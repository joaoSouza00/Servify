import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { useNavigate } from 'react-router'
import mailIcon from '../../../assets/icons/mail.svg'
import userIcon from '../../../assets/icons/user-field.svg'
import { Alert } from '../../../components/ui/Alert'
import { Button } from '../../../components/ui/Button'
import { TextField } from '../../../components/ui/TextField'
import { TopBar } from '../../../components/ui/TopBar'
import { ApiError, errorMessage } from '../../../lib/api'
import { applyFieldErrors } from '../../../lib/forms'
import { useAuth } from '../../auth/AuthContext'
import { updateAccount } from '../api'
import { accountSchema, type AccountData, type AccountInput } from '../schemas'

/** US04 — Editar dados. */
export function EditAccountPage() {
  const navigate = useNavigate()
  const { session, request, updateUser } = useAuth()
  const [formError, setFormError] = useState<string | null>(null)

  const {
    register,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<AccountInput, unknown, AccountData>({
    resolver: zodResolver(accountSchema),
    mode: 'onTouched',
    defaultValues: { name: session?.user.name ?? '', email: session?.user.email ?? '' },
  })

  async function onSubmit(data: AccountData) {
    setFormError(null)
    try {
      updateUser(await updateAccount(request, data))
      navigate('/conta', { replace: true, state: { message: 'Dados atualizados.' } })
    } catch (error) {
      if (error instanceof ApiError && error.status === 409) {
        setError('email', { message: error.message }, { shouldFocus: true })
      } else if (!applyFieldErrors(error, setError, ['name', 'email'])) {
        setFormError(errorMessage(error, 'Não foi possível salvar. Tente novamente.'))
      }
    }
  }

  return (
    <>
      <TopBar title="Editar dados" backTo="/conta" />
      <form
        noValidate
        onSubmit={handleSubmit(onSubmit)}
        className="flex flex-1 flex-col gap-4 px-6 pt-4 pb-6"
      >
        {formError && <Alert tone="error">{formError}</Alert>}
        <TextField
          label="Nome completo"
          icon={userIcon}
          autoComplete="name"
          error={errors.name?.message}
          {...register('name')}
        />
        <TextField
          label="E-mail"
          icon={mailIcon}
          type="email"
          inputMode="email"
          autoComplete="email"
          error={errors.email?.message}
          {...register('email')}
        />
        <Button type="submit" loading={isSubmitting}>
          {isSubmitting ? 'Salvando…' : 'Salvar alterações'}
        </Button>
      </form>
    </>
  )
}
