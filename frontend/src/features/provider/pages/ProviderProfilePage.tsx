import { zodResolver } from '@hookform/resolvers/zod'
import { useEffect, useId, useState } from 'react'
import { Controller, useForm, useWatch } from 'react-hook-form'
import { useNavigate } from 'react-router'
import cameraIcon from '../../../assets/icons/camera.svg'
import mapPinIcon from '../../../assets/icons/map-pin.svg'
import whatsappIcon from '../../../assets/icons/whatsapp.svg'
import { Alert } from '../../../components/ui/Alert'
import { Button } from '../../../components/ui/Button'
import { Icon } from '../../../components/ui/Icon'
import { TextAreaField } from '../../../components/ui/TextAreaField'
import { TextField } from '../../../components/ui/TextField'
import { TopBar } from '../../../components/ui/TopBar'
import { errorMessage } from '../../../lib/api'
import { applyFieldErrors } from '../../../lib/forms'
import { imageError, ACCEPTED_IMAGE_TYPES } from '../../../lib/images'
import { formatWhatsApp, normalizeWhatsApp } from '../../../lib/whatsapp'
import { useAuth } from '../../auth/AuthContext'
import { changeAvatar, getCategories, getProviderProfile, saveProviderProfile } from '../api'
import { CategoryCombobox } from '../components/CategoryCombobox'
import {
  providerProfileSchema,
  type ProviderProfileData,
  type ProviderProfileInput,
} from '../schemas'
import type { Category, ProviderProfile } from '../types'
import { imageUrl } from '../../../lib/imageUrl'

const FIELDS = [
  'professionalName',
  'categoryId',
  'city',
  'neighborhood',
  'whatsapp',
  'bio',
] as const
const BIO_MAX = 500

/** Tela 08 · Completar perfil profissional (US03). */
export function ProviderProfilePage() {
  const navigate = useNavigate()
  const { request } = useAuth()
  const [categories, setCategories] = useState<Category[] | null>(null)
  const [profile, setProfile] = useState<ProviderProfile | null>(null)
  const [loadError, setLoadError] = useState<string | null>(null)
  const [formError, setFormError] = useState<string | null>(null)
  const [avatarFile, setAvatarFile] = useState<File | null>(null)
  const [avatarPreview, setAvatarPreview] = useState<string | null>(null)
  const [avatarError, setAvatarError] = useState<string | null>(null)
  const avatarInputId = useId()

  const {
    register,
    handleSubmit,
    reset,
    setError,
    control,
    formState: { errors, isSubmitting },
  } = useForm<ProviderProfileInput, unknown, ProviderProfileData>({
    resolver: zodResolver(providerProfileSchema),
    mode: 'onTouched',
    defaultValues: {
      professionalName: '',
      categoryId: '',
      city: '',
      neighborhood: '',
      whatsapp: '',
      bio: '',
    },
  })
  const bio = useWatch({ control, name: 'bio' }) ?? ''

  useEffect(() => {
    let active = true
    Promise.all([getCategories(), getProviderProfile(request)])
      .then(([loadedCategories, loadedProfile]) => {
        if (!active) return
        setCategories(loadedCategories)
        setProfile(loadedProfile)
        reset({
          professionalName: loadedProfile.professionalName ?? '',
          categoryId: loadedProfile.categoryId ? String(loadedProfile.categoryId) : '',
          city: loadedProfile.city ?? '',
          neighborhood: loadedProfile.neighborhood ?? '',
          whatsapp: formatWhatsApp(loadedProfile.whatsapp),
          bio: loadedProfile.bio ?? '',
        })
      })
      .catch((error) => {
        if (active) setLoadError(errorMessage(error, 'Não foi possível carregar o perfil.'))
      })
    return () => {
      active = false
    }
  }, [request, reset])

  useEffect(
    () => () => {
      if (avatarPreview) URL.revokeObjectURL(avatarPreview)
    },
    [avatarPreview],
  )

  async function chooseAvatar(file: File | undefined) {
    if (!file) return
    const error = await imageError(file)
    setAvatarError(error)
    if (error) return
    setAvatarFile(file)
    setAvatarPreview(URL.createObjectURL(file))
  }

  async function onSubmit(data: ProviderProfileData) {
    setFormError(null)
    try {
      let saved = await saveProviderProfile(request, {
        ...data,
        whatsapp: normalizeWhatsApp(data.whatsapp) ?? data.whatsapp,
      })
      if (avatarFile) {
        try {
          saved = await changeAvatar(request, avatarFile)
        } catch (error) {
          setProfile(saved)
          setAvatarError(
            errorMessage(
              error,
              'Os dados foram salvos, mas a foto não foi enviada. Tente de novo.',
            ),
          )
          return
        }
      }
      navigate('/conta', {
        replace: true,
        state: {
          message: saved.completed
            ? 'Perfil profissional salvo.'
            : 'Perfil profissional salvo! Adicione uma foto para aparecer nas buscas.',
        },
      })
    } catch (error) {
      if (!applyFieldErrors(error, setError, FIELDS)) {
        setFormError(errorMessage(error, 'Não foi possível salvar o perfil. Tente novamente.'))
      }
    }
  }

  const isFirstTime = profile !== null && !profile.exists

  return (
    <>
      <TopBar title="Perfil profissional" backTo={isFirstTime ? '/' : '/conta'} />

      {loadError && (
        <div className="px-6 pt-4">
          <Alert tone="error">{loadError}</Alert>
        </div>
      )}
      {!categories && !loadError && <p className="px-6 pt-4 text-sm text-slate-500">Carregando…</p>}

      {categories && (
        <form
          noValidate
          onSubmit={handleSubmit(onSubmit)}
          className="flex flex-1 flex-col gap-3 px-6 pt-4 pb-6"
        >
          {isFirstTime && (
            <div className="flex flex-col gap-1">
              <div className="flex justify-between text-xs">
                <span className="text-brand-700 font-medium">Etapa 2 de 2</span>
                <span className="text-slate-500">Quase lá</span>
              </div>
              <div className="bg-brand-700 h-1.5 rounded-full" />
            </div>
          )}

          {formError && <Alert tone="error">{formError}</Alert>}

          <div className="flex items-center gap-4 py-1">
            {avatarPreview || profile?.avatarUrl ? (
              <img
                src={avatarPreview ?? imageUrl(profile?.avatarUrl ?? '', 'avatar')}
                alt="Foto de perfil"
                className="size-18 shrink-0 rounded-full object-cover"
              />
            ) : (
              <span className="flex size-18 shrink-0 items-center justify-center rounded-full border border-dashed border-slate-200 bg-slate-100 text-slate-500">
                <Icon src={cameraIcon} size={32} />
              </span>
            )}
            <div className="flex flex-col gap-1">
              <p className="text-sm font-semibold text-slate-900">Foto de perfil</p>
              <p className={`text-xs ${avatarError ? 'text-red-600' : 'text-slate-500'}`}>
                {avatarError ?? 'JPG, PNG ou WEBP, até 5 MB'}
              </p>
              <label
                htmlFor={avatarInputId}
                className="text-brand-700 has-focus-visible:outline-brand-700 cursor-pointer text-xs font-medium hover:underline has-focus-visible:outline-2"
              >
                {avatarPreview || profile?.avatarUrl ? 'Trocar foto' : 'Escolher foto'}
                <input
                  id={avatarInputId}
                  type="file"
                  accept={ACCEPTED_IMAGE_TYPES.join(',')}
                  className="sr-only"
                  onChange={(event) => {
                    chooseAvatar(event.target.files?.[0])
                    event.target.value = ''
                  }}
                />
              </label>
            </div>
          </div>

          <TextField
            label="Nome profissional"
            placeholder="Carlos Reformas"
            error={errors.professionalName?.message}
            {...register('professionalName')}
          />
          <Controller
            control={control}
            name="categoryId"
            render={({ field }) => (
              <CategoryCombobox
                ref={field.ref}
                label="Profissão"
                categories={categories}
                value={field.value ? Number(field.value) : null}
                onChange={(id) => field.onChange(id === null ? '' : String(id))}
                onBlur={field.onBlur}
                error={errors.categoryId?.message}
                hint="Não achou a sua? Escolha Outros e explique na descrição."
              />
            )}
          />
          <div className="grid grid-cols-2 gap-3">
            <TextField
              label="Cidade"
              icon={mapPinIcon}
              placeholder="Porto Alegre"
              autoComplete="address-level2"
              error={errors.city?.message}
              {...register('city')}
            />
            <TextField
              label="Bairro"
              placeholder="Menino Deus"
              error={errors.neighborhood?.message}
              {...register('neighborhood')}
            />
          </div>
          <TextField
            label="WhatsApp"
            icon={whatsappIcon}
            type="tel"
            inputMode="tel"
            placeholder="(51) 99999-9999"
            autoComplete="tel-national"
            error={errors.whatsapp?.message}
            {...register('whatsapp')}
          />
          <TextAreaField
            label="Sobre você"
            placeholder="Conte sobre sua experiência e os serviços que oferece."
            maxLength={BIO_MAX}
            length={bio.length}
            error={errors.bio?.message}
            {...register('bio')}
          />

          <Button type="submit" loading={isSubmitting} className="mt-1">
            {isSubmitting ? 'Salvando…' : isFirstTime ? 'Concluir perfil' : 'Salvar alterações'}
          </Button>
        </form>
      )}
    </>
  )
}
