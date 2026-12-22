import { zodResolver } from '@hookform/resolvers/zod'
import { useEffect, useRef, useState, type ReactNode } from 'react'
import { Controller, useForm, useWatch } from 'react-hook-form'
import { Alert } from '../../../components/ui/Alert'
import { Button } from '../../../components/ui/Button'
import { TextAreaField } from '../../../components/ui/TextAreaField'
import { TextField } from '../../../components/ui/TextField'
import { ApiError, errorMessage } from '../../../lib/api'
import { applyFieldErrors } from '../../../lib/forms'
import { imageError } from '../../../lib/images'
import { CategoryCombobox } from '../../provider/components/CategoryCombobox'
import type { Category } from '../../provider/types'
import { postSchema, type PostData, type PostInput } from '../schemas'
import { PhotoPicker, type Photo } from './PhotoPicker'

const MAX_PHOTOS = 5
const DESCRIPTION_MAX = 1000

type PostFormProps = {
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

/** Formulário das telas 10 (nova publicação) e 12 (editar publicação). */
export function PostForm({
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
  const description = useWatch({ control, name: 'description' }) ?? ''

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
    const added = valid.slice(0, room).map((file) => ({
      id: crypto.randomUUID(),
      file,
      preview: URL.createObjectURL(file),
    }))
    setPhotos((current) => [...current, ...added])
    setPhotoError(
      invalid ??
        (valid.length > room ? `Você pode enviar no máximo ${MAX_PHOTOS} fotos.` : undefined),
    )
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
      className="flex flex-1 flex-col gap-3 px-6 pt-4 pb-6"
    >
      {formError && <Alert tone="error">{formError}</Alert>}

      <PhotoPicker
        photos={photos}
        max={MAX_PHOTOS}
        error={photoError}
        onAdd={addPhotos}
        onRemove={removePhoto}
      />
      <TextAreaField
        label="Descrição"
        placeholder="Conte sobre o serviço realizado..."
        maxLength={DESCRIPTION_MAX}
        length={description.length}
        error={errors.description?.message}
        {...register('description')}
      />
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
      <div className="grid grid-cols-2 gap-3">
        <TextField
          label="Preço mínimo"
          inputMode="decimal"
          placeholder="R$ 800"
          error={errors.priceMin?.message}
          {...register('priceMin')}
        />
        <TextField
          label="Preço máximo"
          inputMode="decimal"
          placeholder="R$ 2.000"
          error={errors.priceMax?.message}
          {...register('priceMax')}
        />
      </div>
      <p className="-mt-1 text-xs text-slate-500">
        Opcional. Sem preço, a publicação mostra “Sob consulta”.
      </p>

      <Button type="submit" loading={isSubmitting}>
        {isSubmitting ? submittingLabel : submitLabel}
      </Button>
      {children}
    </form>
  )
}
