import type { FieldValues, Path, UseFormSetError } from 'react-hook-form'
import { ApiError } from './api'

/** Coloca nos campos do formulário os erros de campo devolvidos pela API. */
export function applyFieldErrors<T extends FieldValues>(
  error: unknown,
  setError: UseFormSetError<T>,
  fields: readonly Path<T>[],
): boolean {
  if (!(error instanceof ApiError)) return false
  const known: readonly string[] = fields
  const matches = (error.problem.errors ?? []).filter((e) => known.includes(e.field))
  matches.forEach((e, index) =>
    setError(e.field as Path<T>, { message: e.message }, { shouldFocus: index === 0 }),
  )
  return matches.length > 0
}
