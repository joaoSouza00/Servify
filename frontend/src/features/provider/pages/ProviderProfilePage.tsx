import { zodResolver } from '@hookform/resolvers/zod'
import { useEffect, useState } from 'react'
import { useForm, useWatch } from 'react-hook-form'
import { useNavigate } from 'react-router'
import cameraIcon from '../../../assets/icons/camera.svg'
import categoryIcon from '../../../assets/icons/category.svg'
import mapPinIcon from '../../../assets/icons/map-pin.svg'
import whatsappIcon from '../../../assets/icons/whatsapp.svg'
import { Alert } from '../../../components/ui/Alert'
import { Button } from '../../../components/ui/Button'
import { Icon } from '../../../components/ui/Icon'
import { SelectField } from '../../../components/ui/SelectField'
import { TextAreaField } from '../../../components/ui/TextAreaField'
import { TextField } from '../../../components/ui/TextField'
import { TopBar } from '../../../components/ui/TopBar'
import { errorMessage } from '../../../lib/api'
import { applyFieldErrors } from '../../../lib/forms'
import { formatWhatsApp, normalizeWhatsApp } from '../../../lib/whatsapp'
import { useAuth } from '../../auth/AuthContext'
import { getCategories, getProviderProfile, saveProviderProfile } from '../api'
import {
  providerProfileSchema,
  type ProviderProfileData,
  type ProviderProfileInput,
} from '../schemas'
import type { Category, ProviderProfile } from '../types'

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

  async function onSubmit(data: ProviderProfileData) {
    setFormError(null)
    try {
      const saved = await saveProviderProfile(request, {
        ...data,
        whatsapp: normalizeWhatsApp(data.whatsapp) ?? data.whatsapp,
      })
      navigate('/conta', {
        replace: true,
        state: {
          message: saved.completed
            ? 'Perfil profissional salvo.'
            : 'Perfil profissional salvo! Falta só a foto para você aparecer nas buscas. O envio de fotos chega em breve.',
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
            <span className="flex size-18 items-center justify-center rounded-full border border-dashed border-slate-200 bg-slate-100 text-slate-500">
              <Icon src={cameraIcon} size={32} />
            </span>
            <div className="flex flex-col gap-1">
              <p className="text-sm font-semibold text-slate-900">Foto de perfil</p>
              <p className="text-xs text-slate-500">JPG, PNG ou WEBP, até 5 MB</p>
              <p className="text-xs font-medium text-slate-400">
                Envio de foto disponível em breve
              </p>
            </div>
          </div>

          <TextField
            label="Nome profissional"
            placeholder="Carlos Reformas"
            error={errors.professionalName?.message}
            {...register('professionalName')}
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
