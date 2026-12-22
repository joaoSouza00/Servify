import { useEffect, useState } from 'react'

const VISIBLE_MS = 2500

/** Mensagem curta para o Toast que some sozinha depois de alguns segundos. */
export function useNotice(initial: string | null = null) {
  const [notice, setNotice] = useState(initial)

  useEffect(() => {
    if (!notice) return
    const timer = setTimeout(() => setNotice(null), VISIBLE_MS)
    return () => clearTimeout(timer)
  }, [notice])

  return [notice, setNotice] as const
}
