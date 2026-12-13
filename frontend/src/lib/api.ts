/** Erro de um campo, no formato devolvido pela API (GlobalExceptionHandler). */
export type FieldError = { field: string; message: string }

/** Corpo de erro da API, no padrão Problem Details (RFC 9457). */
export type Problem = {
  title?: string
  detail?: string
  status?: number
  errors?: FieldError[]
}

export class ApiError extends Error {
  readonly status: number
  readonly problem: Problem

  constructor(status: number, problem: Problem) {
    super(problem.detail ?? `Erro ${status}`)
    this.name = 'ApiError'
    this.status = status
    this.problem = problem
  }
}

/**
 * POST na API. Em desenvolvimento, o Vite encaminha /api para o backend.
 * `credentials: 'include'` faz o navegador enviar e gravar o cookie do refresh token.
 * Respostas sem corpo (204) devolvem `undefined`.
 */
export async function apiPost<T>(path: string, body?: unknown): Promise<T> {
  let response: Response
  try {
    response = await fetch(`/api${path}`, {
      method: 'POST',
      headers: body === undefined ? undefined : { 'Content-Type': 'application/json' },
      credentials: 'include',
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    throw new ApiError(0, {
      detail: 'Não foi possível conectar ao servidor. Verifique sua conexão.',
    })
  }

  if (response.status === 204) {
    return undefined as T
  }
  const data: unknown = await response.json().catch(() => ({}))
  if (!response.ok) {
    throw new ApiError(response.status, data as Problem)
  }
  return data as T
}
