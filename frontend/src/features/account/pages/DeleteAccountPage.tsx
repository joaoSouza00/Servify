import { useState, type FormEvent } from 'react'
import { useNavigate } from 'react-router'
import lockIcon from '../../../assets/icons/lock.svg'
import { Alert } from '../../../components/ui/Alert'
import { TextField } from '../../../components/ui/TextField'
import { TopBar } from '../../../components/ui/TopBar'
import { ApiError, errorMessage } from '../../../lib/api'
import { useAuth } from '../../auth/AuthContext'
import { deleteAccount } from '../api'

/** US14 — Excluir conta (RN22). */
export function DeleteAccountPage() {
  const navigate = useNavigate()
  const { request, session, signOut } = useAuth()
  const [password, setPassword] = useState('')
  const [passwordError, setPasswordError] = useState<string | undefined>()
  const [formError, setFormError] = useState<string | null>(null)
  const [deleting, setDeleting] = useState(false)
  const isProvider = session?.user.role === 'PROVIDER'

  async function submit(event: FormEvent) {
    event.preventDefault()
    setFormError(null)
    if (!password) {
      setPasswordError('Informe sua senha para confirmar.')
      return
    }
    setDeleting(true)
    try {
      await deleteAccount(request, password)
      // Sai da rota protegida antes de limpar a sessão; senão o RequireAuth manda para o login.
      navigate('/', { replace: true, state: { message: 'Sua conta foi excluída.' } })
      await signOut()
    } catch (error) {
      setDeleting(false)
      const field =
        error instanceof ApiError && error.problem.errors?.find((e) => e.field === 'password')
      if (field) setPasswordError(field.message)
      else setFormError(errorMessage(error, 'Não foi possível excluir a conta. Tente novamente.'))
    }
  }

  return (
    <>
      <TopBar title="Excluir conta" backTo="/conta" />
      <form noValidate onSubmit={submit} className="flex flex-1 flex-col gap-4 px-6 pt-4 pb-6">
        {formError && <Alert tone="error">{formError}</Alert>}

        <div className="rounded-2xl border border-red-200 bg-red-50 p-4 text-sm text-red-800">
          <p className="font-semibold">Essa ação não pode ser desfeita.</p>
          <ul className="mt-2 list-disc space-y-1 pl-5">
            <li>Seu nome, e-mail e senha são apagados.</li>
            {isProvider && (
              <li>Seu perfil profissional e suas publicações deixam de aparecer no Servify.</li>
            )}
            {!isProvider && (
              <li>Suas avaliações continuam visíveis, assinadas como “Usuário removido”.</li>
            )}
            <li>Você sai de todos os dispositivos.</li>
          </ul>
        </div>

        <TextField
          label="Senha"
          icon={lockIcon}
          type="password"
          autoComplete="current-password"
          value={password}
          onChange={(event) => {
            setPassword(event.target.value)
            setPasswordError(undefined)
          }}
          error={passwordError}
        />

        <button
          type="submit"
          disabled={deleting}
          className="mt-auto h-12 rounded-xl bg-red-600 text-sm font-semibold text-white hover:bg-red-700 disabled:opacity-60"
        >
          {deleting ? 'Excluindo…' : 'Excluir minha conta'}
        </button>
      </form>
    </>
  )
}
