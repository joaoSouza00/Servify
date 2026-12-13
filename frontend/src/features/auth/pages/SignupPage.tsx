import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { useNavigate } from 'react-router'
import briefcaseIcon from '../../../assets/icons/briefcase.svg'
import lockIcon from '../../../assets/icons/lock.svg'
import mailIcon from '../../../assets/icons/mail.svg'
import userFieldIcon from '../../../assets/icons/user-field.svg'
import userIcon from '../../../assets/icons/user.svg'
import { Button } from '../../../components/ui/Button'
import { TextField } from '../../../components/ui/TextField'
import { TopBar } from '../../../components/ui/TopBar'
import { ApiError } from '../../../lib/api'
import { register as registerAccount } from '../api'
import { useAuth } from '../AuthContext'
import { AccountTypeCard } from '../components/AccountTypeCard'
import { signupSchema, type SignupData, type SignupInput } from '../schemas'

const FIELDS = ['name', 'email', 'password', 'role'] as const
type Field = (typeof FIELDS)[number]

function isField(value: string): value is Field {
  return (FIELDS as readonly string[]).includes(value)
}

/** Tela 06 · Cadastro (US01). */
export function SignupPage() {
  const navigate = useNavigate()
  const { signIn } = useAuth()
  const [formError, setFormError] = useState<string | null>(null)

  const {
    register,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<SignupInput, unknown, SignupData>({
    resolver: zodResolver(signupSchema),
    mode: 'onTouched',
  })

  async function onSubmit(data: SignupData) {
    setFormError(null)
    try {
      const response = await registerAccount(data)
      signIn(response)
      // Prestador segue para a etapa 2: perfil profissional (US03).
      navigate(response.user.role === 'PROVIDER' ? '/perfil-profissional' : '/', { replace: true })
    } catch (error) {
      handleApiError(error)
    }
  }

  /** Mostra o erro da API no campo certo; o que não for de campo vai para o topo. */
  function handleApiError(error: unknown) {
    if (!(error instanceof ApiError)) {
      setFormError('Ocorreu um erro inesperado. Tente novamente.')
      return
    }
    if (error.status === 409) {
      setError('email', { message: error.message }, { shouldFocus: true })
      return
    }
    const fieldErrors = error.problem.errors?.filter((e) => isField(e.field)) ?? []
    if (fieldErrors.length > 0) {
      fieldErrors.forEach((e) => setError(e.field as Field, { message: e.message }))
      return
    }
    setFormError(
      error.status === 0
        ? error.message
        : 'Não foi possível criar a conta agora. Tente novamente em instantes.',
    )
  }

  return (
    <>
      <TopBar title="Criar conta" backTo="/" />

      <form
        noValidate
        onSubmit={handleSubmit(onSubmit)}
        className="flex flex-1 flex-col gap-4 px-6 pt-4 pb-6"
      >
        {formError && (
          <p role="alert" className="rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700">
            {formError}
          </p>
        )}

        <fieldset
          className="flex flex-col gap-4"
          aria-invalid={errors.role ? true : undefined}
          aria-describedby={errors.role ? 'role-error' : undefined}
        >
          <legend className="mb-4 text-lg font-semibold text-slate-900">
            Como você quer usar o Servify?
          </legend>
          <div className="flex gap-3">
            <AccountTypeCard
              value="CLIENT"
              icon={userIcon}
              title="Quero contratar"
              description="Encontre e avalie profissionais"
              {...register('role')}
            />
            <AccountTypeCard
              value="PROVIDER"
              icon={briefcaseIcon}
              title="Ofereço serviços"
              description="Mostre seu trabalho e receba contatos"
              {...register('role')}
            />
          </div>
          {errors.role && (
            <p id="role-error" className="-mt-2 text-xs text-red-600">
              {errors.role.message}
            </p>
          )}
        </fieldset>

        <div className="flex flex-col gap-3">
          <TextField
            label="Nome completo"
            icon={userFieldIcon}
            placeholder="Carlos Souza"
            autoComplete="name"
            error={errors.name?.message}
            {...register('name')}
          />
          <TextField
            label="E-mail"
            icon={mailIcon}
            type="email"
            placeholder="carlos@email.com"
            autoComplete="email"
            inputMode="email"
            error={errors.email?.message}
            {...register('email')}
          />
          <TextField
            label="Senha"
            icon={lockIcon}
            type="password"
            autoComplete="new-password"
            error={errors.password?.message}
            hint="Mínimo de 8 caracteres, com letras e números."
            {...register('password')}
          />
        </div>

        <Button type="submit" loading={isSubmitting}>
          {isSubmitting ? 'Criando conta…' : 'Continuar'}
        </Button>

        <p className="text-center text-xs text-slate-500">
          Ao continuar, você concorda com os Termos de Uso e a Política de Privacidade.
        </p>
      </form>
    </>
  )
}
