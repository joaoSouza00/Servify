import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router'
import moreIcon from '../../../assets/icons/more-vertical.svg'
import trashIcon from '../../../assets/icons/trash.svg'
import { Icon } from '../../../components/ui/Icon'
import { OverlayButton } from '../../../components/ui/OverlayButton'

type PostActionsMenuProps = {
  postId: string
  onDelete: () => void
  className?: string
}

/** Menu "⋮" do autor no detalhe da publicação: editar ou excluir. */
export function PostActionsMenu({ postId, onDelete, className = '' }: PostActionsMenuProps) {
  const [open, setOpen] = useState(false)
  const ref = useRef<HTMLDivElement>(null)

  useEffect(() => {
    if (!open) return
    function close(event: MouseEvent | KeyboardEvent) {
      if (
        event instanceof KeyboardEvent
          ? event.key === 'Escape'
          : !ref.current?.contains(event.target as Node)
      ) {
        setOpen(false)
      }
    }
    document.addEventListener('mousedown', close)
    document.addEventListener('keydown', close)
    return () => {
      document.removeEventListener('mousedown', close)
      document.removeEventListener('keydown', close)
    }
  }, [open])

  return (
    <div ref={ref} className={className}>
      <OverlayButton icon={moreIcon} label="Mais opções" onClick={() => setOpen((v) => !v)} />
      {open && (
        <div
          role="menu"
          className="absolute top-12 right-0 z-10 w-52 overflow-hidden rounded-xl border border-slate-200 bg-white py-1 shadow-lg"
        >
          <Link
            role="menuitem"
            to={`/publicacao/${postId}/editar`}
            className="block px-4 py-3 text-sm text-slate-900 hover:bg-slate-50"
          >
            Editar publicação
          </Link>
          <button
            type="button"
            role="menuitem"
            onClick={() => {
              setOpen(false)
              onDelete()
            }}
            className="flex w-full items-center gap-2 px-4 py-3 text-left text-sm text-red-600 hover:bg-red-50"
          >
            <Icon src={trashIcon} size={16} />
            Excluir publicação
          </button>
        </div>
      )}
    </div>
  )
}
