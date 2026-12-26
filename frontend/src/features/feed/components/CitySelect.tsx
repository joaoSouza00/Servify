import chevronIcon from '../../../assets/icons/chevron-right.svg'
import mapPinIcon from '../../../assets/icons/map-pin.svg'
import { Icon } from '../../../components/ui/Icon'

type CitySelectProps = {
  cities: string[]
  value: string | null
  onChange: (city: string | null) => void
}

/** Cidade do feed (RN27). O select nativo abre a lista do próprio celular. */
export function CitySelect({ cities, value, onChange }: CitySelectProps) {
  return (
    <label className="text-brand-700 has-focus-visible:outline-brand-700 relative flex h-10 max-w-[60%] min-w-0 items-center gap-1.5 rounded-full border border-slate-200 bg-white px-3.5 text-sm font-semibold hover:bg-slate-50 has-focus-visible:outline-2">
      <Icon src={mapPinIcon} size={18} />
      <span className="sr-only">Cidade</span>
      <span aria-hidden="true" className="truncate">
        {value ?? 'Todas as cidades'}
      </span>
      <Icon src={chevronIcon} size={16} className="rotate-90" />
      <select
        value={value ?? ''}
        onChange={(event) => onChange(event.target.value || null)}
        className="absolute inset-0 size-full cursor-pointer text-base text-slate-900 opacity-0"
      >
        <option value="">Todas as cidades</option>
        {cities.map((city) => (
          <option key={city} value={city}>
            {city}
          </option>
        ))}
      </select>
    </label>
  )
}
