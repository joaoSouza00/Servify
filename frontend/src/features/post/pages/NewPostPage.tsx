import { zodResolver } from '@hookform/resolvers/zod'
import { useEffect, useRef, useState } from 'react'
import { useForm, useWatch } from 'react-hook-form'
import { Link, useNavigate } from 'react-router'
import categoryIcon from '../../../assets/icons/category.svg'
import { Alert } from '../../../components/ui/Alert'
import { Button } from '../../../components/ui/Button'
import { SelectField } from '../../../components/ui/SelectField'
import { TextAreaField } from '../../../components/ui/TextAreaField'
import { TextField } from '../../../components/ui/TextField'
import { TopBar } from '../../../components/ui/TopBar'
import { ApiError, errorMessage } from '../../../lib/api'
import { applyFieldErrors } from '../../../lib/forms'
import { imageError } from '../../../lib/images'
import { useAuth } from '../../auth/AuthContext'
import { getCategories, getProviderProfile } from '../../provider/api'
import type { Category } from '../../provider/types'
import { createPost } from '../api'
import { PhotoPicker, type Photo } from '../components/PhotoPicker'
import { postSchema, type PostData, type PostInput } from '../schemas'

const MAX_PHOTOS = 5
const DESCRIPTION_MAX = 1000

/** Tela 10 · Nova publicação (US05). */
export function NewPostPage() {
  const navigate = useNavigate()
  const { request } = useAuth()
  const [categories, setCategories] = useState<Category[] | null>(null)
  const [hasProfile, setHasProfile] = useState(true)
  const [loadError, setLoadError] = useState<string | null>(null)
  const [formError, setFormError] = useState<string | null>(null)
  const [photos, setPhotos] = useState<Photo[]>([])
  const [photoError, setPhotoError] = useState<string | undefined>()
  const photosRef = useRef(photos)

  const {
    register,
    handleSubmit,
    reset,
    setError,
    control,
    formState: { errors, isSubmitting },
  } = useForm<PostInput, unknown, PostData>({
    resolver: zodResolver(postSchema),
    mode: 'onTouched',
    defaultValues: { description: '', categoryId: '', priceMin: '', priceMax: '' },
  })
  const description = useWatch({ control, name: 'description' }) ?? ''

  useEffect(() => {
    let active = true
    Promise.all([getCategories(), getProviderProfile(request)])
      .then(([loadedCategories, profile]) => {
        if (!active) return
        setCategories(loadedCategories)
        setHasProfile(profile.exists)
        reset({
          description: '',
          categoryId: profile.categoryId ? String(profile.categoryId) : '',
          priceMin: '',
          priceMax: '',
        })
      })
      .catch((error) => {
        if (active) setLoadError(errorMessage(error, 'Não foi possível carregar a página.'))
      })
    return () => {
      active = false
    }
  }, [request, reset])

  useEffect(() => {
    photosRef.current = photos
  }, [photos])

  // Libera as prévias (object URLs) ao sair da tela.
  useEffect(
    () => () => photosRef.current.forEach((photo) => URL.revokeObjectURL(photo.preview)),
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
    if (photo) URL.revokeObjectURL(photo.preview)
    setPhotos(photos.filter((p) => p.id !== id))
    setPhotoError(undefined)
  }

  function checkPhotos() {
    if (photos.length === 0) setPhotoError('Adicione pelo menos uma foto.')
    return photos.length > 0
  }

  async function onSubmit(data: PostData) {
    setFormError(null)
    if (!checkPhotos()) return
    try {
      const post = await createPost(
        request,
        data,
        photos.map((photo) => photo.file),
      )
      navigate(`/p/${post.provider.slug}`, {
        replace: true,
        state: { message: 'Publicação criada!' },
      })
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
        setFormError(errorMessage(error, 'Não foi possível publicar. Tente novamente.'))
      }
    }
  }

  return (
    <>
      <TopBar title="Nova publicação" backTo="/conta" />

      {loadError && (
        <div className="px-6 pt-4">
          <Alert tone="error">{loadError}</Alert>
        </div>
      )}
      {!categories && !loadError && <p className="px-6 pt-4 text-sm text-slate-500">Carregando…</p>}

      {categories && !hasProfile && (
        <div className="flex flex-col gap-3 px-6 pt-4">
          <Alert tone="error">Salve o perfil profissional antes de publicar.</Alert>
          <Link
            to="/perfil-profissional"
            className="text-brand-700 text-sm font-semibold hover:underline"
          >
            Completar perfil profissional
          </Link>
        </div>
      )}

      {categories && hasProfile && (
        <form
          noValidate
          onSubmit={handleSubmit(onSubmit, checkPhotos)}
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
          <SelectField
            label="Categoria"
            icon={categoryIcon}
            placeholder="Escolha uma categoria"
            options={categories.map((c) => ({ value: String(c.id), label: c.name }))}
            error={errors.categoryId?.message}
            {...register('categoryId')}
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
            {isSubmitting ? 'Publicando…' : 'Publicar'}
          </Button>
        </form>
      )}
    </>
  )
}
