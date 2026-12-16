import { useId } from 'react'
import imagePlusIcon from '../../../assets/icons/image-plus.svg'
import xIcon from '../../../assets/icons/x.svg'
import { Icon } from '../../../components/ui/Icon'
import { ACCEPTED_IMAGE_TYPES } from '../../../lib/images'

/** Foto nova (com `file`) ou já salva na publicação (sem `file`; o id é o da imagem no backend). */
export type Photo = {
  id: string
  preview: string
  file?: File
}

type PhotoPickerProps = {
  photos: Photo[]
  max: number
  error?: string
  onAdd: (files: File[]) => void
  onRemove: (id: string) => void
}

/** Fotos do serviço (Figma: Photos). A primeira é a capa (RN08). */
export function PhotoPicker({ photos, max, error, onAdd, onRemove }: PhotoPickerProps) {
  const inputId = useId()

  return (
    <div className="flex flex-col gap-3">
      <div className="flex justify-between text-xs">
        <span className="font-medium text-slate-900">Fotos do serviço</span>
        <span className="text-slate-500">
          {photos.length}/{max}
        </span>
      </div>

      <div className="flex flex-wrap gap-2">
        {photos.map((photo, index) => (
          <div key={photo.id} className="relative size-[100px] overflow-hidden rounded-xl">
            <img src={photo.preview} alt={`Foto ${index + 1}`} className="size-full object-cover" />
            <button
              type="button"
              onClick={() => onRemove(photo.id)}
              aria-label={`Remover foto ${index + 1}`}
              className="absolute top-1.5 right-1.5 flex size-6 items-center justify-center rounded-full bg-white text-slate-700 shadow-sm hover:bg-slate-100"
            >
              <Icon src={xIcon} size={14} />
            </button>
            {index === 0 && (
              <span className="bg-brand-700 absolute bottom-1.5 left-1.5 rounded-full px-2 py-0.5 text-xs font-medium text-white">
                Capa
              </span>
            )}
          </div>
        ))}

        {photos.length < max && (
          <label
            htmlFor={inputId}
            className="border-brand-700 bg-brand-50 text-brand-700 hover:bg-brand-100 has-focus-visible:outline-brand-700 flex size-[100px] cursor-pointer flex-col items-center justify-center gap-1 rounded-xl border-[1.5px] border-dashed has-focus-visible:outline-2 has-focus-visible:outline-offset-2"
          >
            <Icon src={imagePlusIcon} size={24} />
            <span className="text-xs font-medium">Adicionar</span>
            <input
              id={inputId}
              type="file"
              accept={ACCEPTED_IMAGE_TYPES.join(',')}
              multiple
              className="sr-only"
              onChange={(event) => {
                onAdd(Array.from(event.target.files ?? []))
                event.target.value = ''
              }}
            />
          </label>
        )}
      </div>

      <p
        className={`text-xs ${error ? 'text-red-600' : 'text-slate-500'}`}
        role={error ? 'alert' : undefined}
      >
        {error ?? 'Até 5 fotos (JPG, PNG ou WEBP, até 5 MB cada). A primeira é a capa.'}
      </p>
    </div>
  )
}
