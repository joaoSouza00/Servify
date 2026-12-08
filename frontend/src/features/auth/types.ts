export type Role = 'CLIENT' | 'PROVIDER'

export type User = {
  id: string
  name: string
  email: string
  role: Role
}

/** Resposta de cadastro e login. O refresh token vem em cookie HttpOnly, não aqui. */
export type AuthResponse = {
  accessToken: string
  tokenType: 'Bearer'
  expiresIn: number
  user: User
}
