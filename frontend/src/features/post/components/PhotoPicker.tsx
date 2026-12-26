import { useState, type ReactNode } from 'react'
import imagePlusIcon from '../../../assets/icons/image-plus.svg'
import trashIcon from '../../../assets/icons/trash.svg'
import { Icon } from '../../../components/ui/Icon'
import { ACCEPTED_IMAGE_TYPES } from '../../../lib/images'
import type { Photo } from '../photos'

type PhotoPickerProps = {
  photos: Photo[]
  max: number
  error?: string
  onAdd: (files: File[]) => void
  onReplace: (id: string, file: File) => void
  onRemove: (id: string) => void
  onMakeCover: (id: string) => void
}

const pill =
  'flex h-10 items-center gap-1.5 rounded-full bg-white px-3.5 text-sm font-semibold text-slate-900 shadow-sm hover:bg-slate-50'

/** Fotos no mesmo lugar e tamanho em que aparecem na publicação. A primeira é a capa (RN08). */
export function PhotoPicker({
  photos,
  max,
  error,
  onAdd,
  onReplace,
  onRemove,
  onMakeCover,
}: PhotoPickerProps) {
  const [currentIndex, setCurrentIndex] = useState(0)
  const index = Math.min(currentIndex, Math.max(photos.length - 1, 0))
  const current = photos[index]

  return (
    <section aria-label="Fotos do serviço">
      <div
        className={`relative h-[360px] overflow-hidden bg-slate-100 lg:aspect-square lg:h-auto lg:rounded-2xl ${
          error ? 'ring-2 ring-red-600 ring-inset' : ''
        }`}
      >
        {current ? (
          <>
            <img
              src={current.preview}
              alt={`Foto ${index + 1} de ${photos.length}`}
              className="size-full object-cover"
            />
            {index === 0 && (
              <span className="bg-brand-700 absolute top-4 left-4 rounded-full px-3 py-1 text-xs font-medium text-white">
                Capa
              </span>
            )}
            <span className="absolute top-4 right-4 rounded-full bg-slate-900/70 px-2.5 py-1 text-xs font-medium text-white">
              {index + 1}/{photos.length}
            </span>
            <div className="absolute inset-x-3 bottom-3 flex flex-wrap justify-center gap-2">
              <FileButton
                className={pill}
                onFiles={([file]) => {
                  if (file) onReplace(current.id, file)
                }}
              >
                <Icon src={imagePlusIcon} size={18} />
                Trocar
              </FileButton>
              {index > 0 && (
                <button
                  type="button"
                  className={pill}
                  onClick={() => {
                    onMakeCover(current.id)
                    setCurrentIndex(0)
                  }}
                >
                  Usar como capa
                </button>
              )}
              <button
                type="button"
                className={`${pill} text-red-600`}
                onClick={() => {
                  onRemove(current.id)
                  setCurrentIndex(Math.max(index - 1, 0))
                }}
              >
                <Icon src={trashIcon} size={18} />
                Remover
              </button>
            </div>
          </>
        ) : (
          <FileButton
            multiple
            onFiles={onAdd}
            className="text-brand-700 hover:bg-brand-50 size-full flex-col items-center justify-center gap-2"
          >
            <Icon src={imagePlusIcon} size={40} />
            <span className="text-base font-semibold">Adicionar fotos do serviço</span>
            <span className="text-xs text-slate-500">Até {max} fotos. A primeira é a capa.</span>
          </FileButton>
        )}
      </div>

      {photos.length > 0 && (
        <div className="flex gap-2 overflow-x-auto px-5 pt-3 pb-1 lg:px-1">
          {photos.map((photo, i) => (
            <button
              key={photo.id}
              type="button"
              aria-label={`Ver foto ${i + 1}`}
              aria-current={i === index}
              onClick={() => setCurrentIndex(i)}
              className={`size-16 shrink-0 overflow-hidden rounded-xl border-2 ${
                i === index ? 'border-brand-700' : 'border-transparent'
              }`}
            >
              <img src={photo.preview} alt="" className="size-full object-cover" />
            </button>
          ))}
          {photos.length < max && (
            <FileButton
              multiple
              onFiles={onAdd}
              className="border-brand-700 bg-brand-50 text-brand-700 hover:bg-brand-100 size-16 shrink-0 items-center justify-center rounded-xl border-[1.5px] border-dashed"
            >
              <Icon src={imagePlusIcon} size={22} />
              <span className="sr-only">Adicionar fotos</span>
            </FileButton>
          )}
        </div>
      )}

      <p
        role={error ? 'alert' : undefined}
        className={`px-5 pt-2 text-xs lg:px-1 ${error ? 'text-red-600' : 'text-slate-500'}`}
      >
        {error ?? 'JPG, PNG ou WEBP, até 5 MB cada.'}
      </p>
    </section>
  )
}

type FileButtonProps = {
  className: string
  multiple?: boolean
  onFiles: (files: File[]) => void
  children: ReactNode
}

function FileButton({ className, multiple = false, onFiles, children }: FileButtonProps) {
  return (
    <label
      className={`has-focus-visible:outline-brand-700 flex cursor-pointer has-focus-visible:outline-2 has-focus-visible:-outline-offset-2 ${className}`}
    >
      {children}
      <input
        type="file"
        accept={ACCEPTED_IMAGE_TYPES.join(',')}
        multiple={multiple}
        className="sr-only"
        onChange={(event) => {
          onFiles(Array.from(event.target.files ?? []))
          event.target.value = ''
        }}
      />
    </label>
  )
}
