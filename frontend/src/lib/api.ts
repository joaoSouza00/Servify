export type FieldError = { field: string; message: string }

/** Corpo de erro da API, no padrão Problem Details (RFC 9457). */
export type Problem = {
  title?: string
  detail?: string
  status?: number
  errors?: FieldError[]
}

/** Página de resultados (PageResponse do backend). */
export type Page<T> = {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  last: boolean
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

export type HttpMethod = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'

type RequestOptions = {
  body?: unknown
  token?: string | null
}

/**
 * Chamada à API. Em desenvolvimento, o Vite encaminha /api para o backend.
 * `credentials: 'include'` faz o navegador enviar e gravar o cookie do refresh token.
 */
export async function apiRequest<T>(
  method: HttpMethod,
  path: string,
  { body, token }: RequestOptions = {},
): Promise<T> {
  const isForm = body instanceof FormData
  const headers: Record<string, string> = {}
  // Com FormData (upload), o navegador define o Content-Type com o boundary do multipart.
  if (body !== undefined && !isForm) headers['Content-Type'] = 'application/json'
  if (token) headers.Authorization = `Bearer ${token}`

  let response: Response
  try {
    response = await fetch(`/api${path}`, {
      method,
      headers,
      credentials: 'include',
      body: body === undefined ? undefined : isForm ? body : JSON.stringify(body),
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

export function apiPost<T>(path: string, body?: unknown) {
  return apiRequest<T>('POST', path, { body })
}

export function apiGet<T>(path: string) {
  return apiRequest<T>('GET', path)
}

/** Requisição autenticada, fornecida pelo AuthProvider (renova o token se ele expirou). */
export type AuthorizedRequest = <T>(method: HttpMethod, path: string, body?: unknown) => Promise<T>

/** Mensagem para o topo do formulário quando o erro não é de um campo específico. */
export function errorMessage(error: unknown, fallback: string) {
  if (
    error instanceof ApiError &&
    (error.status === 0 || (error.status < 500 && error.problem.detail))
  ) {
    return error.message
  }
  return fallback
}
