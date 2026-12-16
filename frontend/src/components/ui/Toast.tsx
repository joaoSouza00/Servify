/** Aviso curto no rodapé da tela (ex.: "Link copiado!"). */
export function Toast({ message }: { message: string | null }) {
  if (!message) return null
  return (
    <p
      role="status"
      className="fixed inset-x-0 bottom-24 z-30 mx-auto w-fit rounded-full bg-slate-900 px-4 py-2 text-sm text-white shadow-lg lg:bottom-6"
    >
      {message}
    </p>
  )
}
