import { useEffect, useId, useRef } from 'react'
import trashIcon from '../../assets/icons/trash.svg'
import { Icon } from './Icon'

type ConfirmDialogProps = {
  open: boolean
  title: string
  description: string
  confirmLabel: string
  busy?: boolean
  error?: string | null
  onConfirm: () => void
  onCancel: () => void
}

/** Confirmação de ação destrutiva (tela 13). Usa o <dialog> nativo: Esc e foco já vêm prontos. */
export function ConfirmDialog({
  open,
  title,
  description,
  confirmLabel,
  busy = false,
  error,
  onConfirm,
  onCancel,
}: ConfirmDialogProps) {
  const ref = useRef<HTMLDialogElement>(null)
  const titleId = useId()

  useEffect(() => {
    const dialog = ref.current
    if (!dialog) return
    if (open && !dialog.open) dialog.showModal()
    if (!open && dialog.open) dialog.close()
  }, [open])

  return (
    <dialog
      ref={ref}
      aria-labelledby={titleId}
      onCancel={(event) => {
        event.preventDefault()
        if (!busy) onCancel()
      }}
      className="m-auto w-[calc(100%-2.5rem)] max-w-[326px] rounded-2xl bg-white p-6 text-center backdrop:bg-slate-900/50"
    >
      <span className="mx-auto flex size-14 items-center justify-center rounded-full bg-red-100 text-red-600">
        <Icon src={trashIcon} size={24} />
      </span>
      <h2 id={titleId} className="mt-4 text-lg font-semibold text-slate-900">
        {title}
      </h2>
      <p className="mt-2 text-sm text-slate-500">{description}</p>
      {error && (
        <p role="alert" className="mt-3 text-sm text-red-600">
          {error}
        </p>
      )}
      <div className="mt-6 grid grid-cols-2 gap-3">
        <button
          type="button"
          onClick={onCancel}
          disabled={busy}
          className="border-brand-700 text-brand-700 hover:bg-brand-50 h-12 rounded-xl border text-sm font-semibold disabled:opacity-60"
        >
          Cancelar
        </button>
        <button
          type="button"
          onClick={onConfirm}
          disabled={busy}
          className="h-12 rounded-xl bg-red-600 text-sm font-semibold text-white hover:bg-red-700 disabled:opacity-60"
        >
          {busy ? 'Excluindo…' : confirmLabel}
        </button>
      </div>
    </dialog>
  )
}
