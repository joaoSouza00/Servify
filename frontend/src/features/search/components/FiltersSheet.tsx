import { useEffect, useRef, useState } from 'react'
import mapPinIcon from '../../../assets/icons/map-pin.svg'
import { Button } from '../../../components/ui/Button'
import { TextField } from '../../../components/ui/TextField'
import type { Category } from '../../provider/types'
import { RATING_OPTIONS } from '../filters'
import type { SearchFilters } from '../types'

type FiltersSheetProps = {
  open: boolean
  filters: SearchFilters
  categories: Category[]
  onApply: (filters: SearchFilters) => void
  onClose: () => void
}

const chip = (active: boolean) =>
  `h-9 rounded-full border px-4 text-sm transition-colors ${
    active
      ? 'border-brand-700 bg-brand-700 font-medium text-white'
      : 'border-slate-200 bg-white text-slate-700 hover:bg-slate-50'
  }`

/** Painel de filtros (tela 14). No celular sobe de baixo; na web aparece no centro. */
export function FiltersSheet({ open, filters, categories, onApply, onClose }: FiltersSheetProps) {
  const ref = useRef<HTMLDialogElement>(null)
  const [draft, setDraft] = useState(filters)

  useEffect(() => {
    const dialog = ref.current
    if (!dialog) return
    if (open && !dialog.open) {
      setDraft(filters)
      dialog.showModal()
    }
    if (!open && dialog.open) dialog.close()
  }, [open, filters])

  return (
    <dialog
      ref={ref}
      aria-label="Filtros"
      onCancel={(event) => {
        event.preventDefault()
        onClose()
      }}
      onClick={(event) => {
        // Clique no fundo escuro fecha o painel.
        if (event.target === event.currentTarget) onClose()
      }}
      className="mx-auto mt-auto mb-0 w-full max-w-none rounded-t-3xl bg-white p-0 backdrop:bg-slate-900/50 sm:my-auto sm:max-w-md sm:rounded-3xl"
    >
      <div className="flex flex-col gap-5 px-6 pt-3 pb-6">
        <span aria-hidden="true" className="mx-auto h-1 w-10 rounded-full bg-slate-200 sm:hidden" />
        <div className="flex items-center justify-between">
          <h2 className="text-lg font-semibold text-slate-900">Filtros</h2>
          <button
            type="button"
            onClick={() => setDraft({ ...draft, categoryId: null, location: '', minRating: null })}
            className="text-brand-700 text-sm font-semibold hover:underline"
          >
            Limpar
          </button>
        </div>

        <TextField
          label="Cidade ou bairro"
          icon={mapPinIcon}
          placeholder="Ex.: Porto Alegre"
          value={draft.location}
          onChange={(event) => setDraft({ ...draft, location: event.target.value })}
        />

        <fieldset className="flex flex-col gap-2">
          <legend className="mb-2 text-xs font-medium text-slate-900">Categoria</legend>
          <div className="flex flex-wrap gap-2">
            {categories.map((category) => (
              <button
                key={category.id}
                type="button"
                aria-pressed={draft.categoryId === category.id}
                onClick={() =>
                  setDraft({
                    ...draft,
                    categoryId: draft.categoryId === category.id ? null : category.id,
                  })
                }
                className={chip(draft.categoryId === category.id)}
              >
                {category.name}
              </button>
            ))}
          </div>
        </fieldset>

        <fieldset className="flex flex-col gap-2">
          <legend className="mb-2 text-xs font-medium text-slate-900">Nota mínima</legend>
          <div className="flex flex-wrap gap-2">
            {RATING_OPTIONS.map((option) => (
              <button
                key={option.label}
                type="button"
                aria-pressed={draft.minRating === option.value}
                onClick={() => setDraft({ ...draft, minRating: option.value })}
                className={chip(draft.minRating === option.value)}
              >
                {option.label}
              </button>
            ))}
          </div>
        </fieldset>

        <Button onClick={() => onApply(draft)}>Ver resultados</Button>
      </div>
    </dialog>
  )
}
