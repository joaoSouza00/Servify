import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { Link, useLocation, useNavigate } from 'react-router'
import lockIcon from '../../../assets/icons/lock.svg'
import mailIcon from '../../../assets/icons/mail.svg'
import { Alert } from '../../../components/ui/Alert'
import { Button } from '../../../components/ui/Button'
import { Logo } from '../../../components/ui/Logo'
import { TextField } from '../../../components/ui/TextField'
import { ApiError } from '../../../lib/api'
import { login } from '../api'
import { useAuth } from '../AuthContext'
import { loginSchema, type LoginData, type LoginInput } from '../schemas'

/** Tela 05 · Login (US02). */
export function LoginPage() {
  const navigate = useNavigate()
  const location = useLocation()
  // Quem chegou aqui vindo de uma tela que pede login volta para ela depois de entrar.
  const state = location.state as { from?: string; message?: string } | null
  const from = state?.from ?? '/'
  const { signIn } = useAuth()
  const [formError, setFormError] = useState<string | null>(null)

  const {
    register,
    handleSubmit,
    resetField,
    formState: { errors, isSubmitting },
  } = useForm<LoginInput, unknown, LoginData>({
    resolver: zodResolver(loginSchema),
    mode: 'onTouched',
  })

  async function onSubmit(data: LoginData) {
    setFormError(null)
    try {
      signIn(await login(data))
      navigate(from, { replace: true })
    } catch (error) {
      // 401 e 429 trazem a mensagem pronta da API; ela é genérica de propósito
      // e não diz se o erro foi no e-mail ou na senha.
      setFormError(
        error instanceof ApiError && (error.status === 0 || error.problem.detail)
          ? error.message
          : 'Não foi possível entrar agora. Tente novamente em instantes.',
      )
      resetField('password')
    }
  }

  return (
    <form
      noValidate
      onSubmit={handleSubmit(onSubmit)}
      className="flex flex-1 flex-col gap-4 px-6 pt-8 pb-6"
    >
      <Logo />

      <div className="flex flex-col gap-1">
        <h1 className="text-2xl leading-[30px] font-bold tracking-[-0.01em] text-slate-900">
          Bem-vindo de volta
        </h1>
        <p className="text-sm text-slate-500">Entre para ver profissionais e suas avaliações.</p>
      </div>

      {state?.message && !formError && <Alert tone="success">{state.message}</Alert>}

      {formError && (
        <p role="alert" className="rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700">
          {formError}
        </p>
      )}

      <div className="flex flex-col gap-4">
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
        <TextField
          label="Senha"
          icon={lockIcon}
          type="password"
          autoComplete="current-password"
          error={errors.password?.message}
          {...register('password')}
        />
        <div className="flex justify-end">
          <Link
            to="/recuperar-senha"
            className="text-brand-700 focus-visible:outline-brand-700 text-xs font-medium hover:underline focus-visible:outline-2"
          >
            Esqueci minha senha
          </Link>
        </div>
      </div>

      <Button type="submit" loading={isSubmitting}>
        {isSubmitting ? 'Entrando…' : 'Entrar'}
      </Button>

      <div className="flex-1 sm:hidden" />

      <p className="text-center text-sm text-slate-500 sm:mt-4">
        Não tem conta?{' '}
        <Link to="/cadastro" className="text-brand-700 font-semibold hover:underline">
          Cadastre-se
        </Link>
      </p>
    </form>
  )
}
