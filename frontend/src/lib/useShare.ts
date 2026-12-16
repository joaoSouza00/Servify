import { useEffect, useState } from 'react'

/**
 * Compartilhamento nativo do celular; sem ele, copia o link.
 * `notice` é a mensagem curta exibida no Toast, que some sozinha.
 */
export function useShare(initialNotice: string | null = null) {
  const [notice, setNotice] = useState(initialNotice)

  useEffect(() => {
    if (!notice) return
    const timer = setTimeout(() => setNotice(null), 2500)
    return () => clearTimeout(timer)
  }, [notice])

  async function share(path: string, title: string) {
    const url = `${window.location.origin}${path}`
    if (navigator.share) {
      try {
        await navigator.share({ title, url })
      } catch {
        // Compartilhamento cancelado pelo usuário.
      }
      return
    }
    try {
      await navigator.clipboard.writeText(url)
      setNotice('Link copiado!')
    } catch {
      setNotice('Não foi possível copiar o link.')
    }
  }

  return { notice, share }
}
