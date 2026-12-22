import { useNotice } from './useNotice'

/** Compartilhamento nativo do celular; sem ele, copia o link e avisa pelo Toast. */
export function useShare(initialNotice: string | null = null) {
  const [notice, setNotice] = useNotice(initialNotice)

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
