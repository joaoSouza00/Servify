import { zodResolver } from '@hookform/resolvers/zod'
import { useEffect, useId, useRef, useState, type ReactNode } from 'react'
import { Controller, useForm, useWatch } from 'react-hook-form'
import tagIcon from '../../../assets/icons/tag.svg'
import { Alert } from '../../../components/ui/Alert'
import { Avatar } from '../../../components/ui/Avatar'
import { Button } from '../../../components/ui/Button'
import { Icon } from '../../../components/ui/Icon'
import { TextField } from '../../../components/ui/TextField'
import { ApiError, errorMessage } from '../../../lib/api'
import { formatPriceRange } from '../../../lib/format'
import { applyFieldErrors } from '../../../lib/forms'
import { imageError } from '../../../lib/images'
import { CategoryCombobox } from '../../provider/components/CategoryCombobox'
import type { Category } from '../../provider/types'
import { moveToCover, replacePhoto, type Photo } from '../photos'
import { parsePrice, postSchema, type PostData, type PostInput } from '../schemas'
import { PhotoPicker } from './PhotoPicker'

const MAX_PHOTOS = 5
const DESCRIPTION_MAX = 1000

type PostFormProps = {
  author: { name: string; avatarUrl: string | null }
  categories: Category[]
  defaultValues: PostInput
  initialPhotos?: Photo[]
  submitLabel: string
  submittingLabel: string
  failureMessage: string
  onSubmit: (data: PostData, photos: Photo[]) => Promise<void>
  /** Ações extras abaixo do botão principal (ex.: excluir). */
  children?: ReactNode
}

let photoCount = 0

// crypto.randomUUID só existe em HTTPS; o app também é aberto por IP na rede local.
function newPhoto(file: File): Photo {
  return { id: `nova-${++photoCount}`, file, preview: URL.createObjectURL(file) }
}

/** Telas 10 e 12: a publicação é editada no mesmo desenho em que vai aparecer (tela 11). */
export function PostForm({
  author,
  categories,
  defaultValues,
  initialPhotos = [],
  submitLabel,
  submittingLabel,
  failureMessage,
  onSubmit,
  children,
}: PostFormProps) {
  const [formError, setFormError] = useState<string | null>(null)
  const [photos, setPhotos] = useState<Photo[]>(initialPhotos)
  const [photoError, setPhotoError] = useState<string | undefined>()
  const photosRef = useRef(photos)

  const {
    register,
    handleSubmit,
    setError,
    control,
    formState: { errors, isSubmitting },
  } = useForm<PostInput, unknown, PostData>({
    resolver: zodResolver(postSchema),
    mode: 'onTouched',
    defaultValues,
  })
  const descriptionId = useId()
  const [description = '', priceMin = '', priceMax = ''] = useWatch({
    control,
    name: ['description', 'priceMin', 'priceMax'],
  })

  useEffect(() => {
    photosRef.current = photos
  }, [photos])

  // As prévias de arquivos novos são object URLs; precisam ser liberadas ao sair da tela.
  useEffect(
    () => () =>
      photosRef.current.forEach((photo) => photo.file && URL.revokeObjectURL(photo.preview)),
    [],
  )

  async function addPhotos(files: File[]) {
    const checks = await Promise.all(files.map(imageError))
    const invalid = checks.find(Boolean)
    const valid = files.filter((_, i) => !checks[i])
    const room = MAX_PHOTOS - photos.length
    const added = valid.slice(0, room).map(newPhoto)
    setPhotos((current) => [...current, ...added])
    setPhotoError(
      invalid ??
        (valid.length > room ? `Você pode enviar no máximo ${MAX_PHOTOS} fotos.` : undefined),
    )
  }

  async function changePhoto(id: string, file: File) {
    const invalid = await imageError(file)
    setPhotoError(invalid ?? undefined)
    if (invalid) return
    const replaced = photos.find((p) => p.id === id)
    if (replaced?.file) URL.revokeObjectURL(replaced.preview)
    const next = newPhoto(file)
    setPhotos((list) => replacePhoto(list, id, next))
  }

  function removePhoto(id: string) {
    const photo = photos.find((p) => p.id === id)
    if (photo?.file) URL.revokeObjectURL(photo.preview)
    setPhotos(photos.filter((p) => p.id !== id))
    setPhotoError(undefined)
  }

  function checkPhotos() {
    if (photos.length === 0) setPhotoError('Adicione pelo menos uma foto.')
    return photos.length > 0
  }

  async function submit(data: PostData) {
    setFormError(null)
    if (!checkPhotos()) return
    try {
      await onSubmit(data, photos)
    } catch (error) {
      if (error instanceof ApiError) {
        const imageProblem = error.problem.errors?.find((e) => e.field === 'images')
        if (imageProblem) {
          setPhotoError(imageProblem.message)
          return
        }
      }
      if (
        !applyFieldErrors(error, setError, ['description', 'categoryId', 'priceMin', 'priceMax'])
      ) {
        setFormError(errorMessage(error, failureMessage))
      }
    }
  }

  return (
    <form
      noValidate
      onSubmit={handleSubmit(submit, checkPhotos)}
      className="mx-auto w-full max-w-[1200px] flex-1 pb-28 lg:grid lg:grid-cols-[minmax(0,1fr)_400px] lg:items-start lg:gap-8 lg:px-6 lg:pt-4 lg:pb-10"
    >
      <PhotoPicker
        photos={photos}
        max={MAX_PHOTOS}
        error={photoError}
        onAdd={addPhotos}
        onReplace={changePhoto}
        onRemove={removePhoto}
        onMakeCover={(id) => setPhotos((list) => moveToCover(list, id))}
      />

      <div className="flex flex-col gap-4 px-5 pt-4 lg:rounded-2xl lg:border lg:border-slate-200 lg:bg-white lg:p-6">
        {formError && <Alert tone="error">{formError}</Alert>}

        <div className="flex items-center gap-3">
          <Avatar src={author.avatarUrl} name={author.name} />
          <span className="truncate text-base font-semibold text-slate-900">{author.name}</span>
        </div>

        <div>
          <label htmlFor={descriptionId} className="sr-only">
            Descrição
          </label>
          <textarea
            id={descriptionId}
            maxLength={DESCRIPTION_MAX}
            placeholder="Conte sobre o serviço realizado..."
            aria-invalid={errors.description ? true : undefined}
            aria-describedby={`${descriptionId}-help`}
            className={`focus:border-brand-700 -mx-3 field-sizing-content min-h-28 w-[calc(100%+24px)] resize-none rounded-xl border border-dashed bg-transparent px-3 py-2 text-base leading-6 text-slate-700 outline-none placeholder:text-slate-500 lg:text-[15px] ${
              errors.description ? 'border-red-600' : 'border-slate-300'
            }`}
            {...register('description')}
          />
          <p
            id={`${descriptionId}-help`}
            className={`flex justify-between gap-3 text-xs ${
              errors.description ? 'text-red-600' : 'text-slate-500'
            }`}
          >
            <span>{errors.description?.message}</span>
            <span>
              {description.length}/{DESCRIPTION_MAX}
            </span>
          </p>
        </div>

        <div className="flex flex-col gap-3 rounded-xl bg-slate-50 p-4">
          <div className="flex items-center justify-between gap-3 text-sm">
            <span className="text-slate-500">Faixa de preço</span>
            <span className="text-brand-700 flex items-center gap-1.5 text-base font-semibold">
              <Icon src={tagIcon} size={18} />
              {formatPriceRange(parsePrice(priceMin), parsePrice(priceMax))}
            </span>
          </div>
          <div className="grid grid-cols-2 gap-3">
            <TextField
              label="Mínimo (opcional)"
              inputMode="decimal"
              placeholder="R$ 800"
              error={errors.priceMin?.message}
              {...register('priceMin')}
            />
            <TextField
              label="Máximo (opcional)"
              inputMode="decimal"
              placeholder="R$ 2.000"
              error={errors.priceMax?.message}
              {...register('priceMax')}
            />
          </div>
          <Controller
            control={control}
            name="categoryId"
            render={({ field }) => (
              <CategoryCombobox
                ref={field.ref}
                label="Categoria"
                categories={categories}
                value={field.value ? Number(field.value) : null}
                onChange={(id) => field.onChange(id === null ? '' : String(id))}
                onBlur={field.onBlur}
                error={errors.categoryId?.message}
              />
            )}
          />
        </div>

        <div className="fixed inset-x-0 bottom-0 z-20 border-t border-slate-200 bg-white px-5 pt-3 pb-[max(12px,env(safe-area-inset-bottom))] lg:static lg:border-0 lg:p-0">
          <Button type="submit" loading={isSubmitting}>
            {isSubmitting ? submittingLabel : submitLabel}
          </Button>
        </div>
        {children}
      </div>
    </form>
  )
}
