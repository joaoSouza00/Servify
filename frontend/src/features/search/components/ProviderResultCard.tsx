import { Link } from 'react-router'
import mapPinIcon from '../../../assets/icons/map-pin.svg'
import { Avatar } from '../../../components/ui/Avatar'
import { Icon } from '../../../components/ui/Icon'
import { RatingSummary } from '../../provider/components/RatingSummary'
import type { ProviderResult } from '../types'
import { imageUrl } from '../../../lib/imageUrl'

/** Card do resultado da busca (tela 03). */
export function ProviderResultCard({ provider }: { provider: ProviderResult }) {
  const place = [provider.neighborhood, provider.city].filter(Boolean).join(' · ')

  return (
    <Link
      to={`/p/${provider.slug}`}
      className="focus-visible:outline-brand-700 flex gap-3 rounded-2xl border border-slate-200 bg-white p-3 hover:border-slate-300 focus-visible:outline-2"
    >
      <Avatar
        src={provider.avatarUrl}
        name={provider.professionalName}
        className="size-14"
        iconSize={26}
      />
      <span className="flex min-w-0 flex-1 flex-col gap-1">
        <span className="truncate text-base font-semibold text-slate-900">
          {provider.professionalName}
        </span>
        <RatingSummary average={provider.ratingAvg} count={provider.ratingCount} compact />
        <span className="flex min-w-0 items-center gap-1 text-xs text-slate-500">
          <Icon src={mapPinIcon} size={14} />
          <span className="truncate">{place}</span>
        </span>
        <span className="bg-brand-50 text-brand-700 mt-1 w-fit rounded-full px-2 py-0.5 text-xs font-medium">
          {provider.categoryName}
        </span>
      </span>
      {provider.coverUrl && (
        <img
          src={imageUrl(provider.coverUrl, 'thumb')}
          alt=""
          loading="lazy"
          className="size-[88px] shrink-0 rounded-xl bg-slate-100 object-cover"
        />
      )}
    </Link>
  )
}

export function ProviderResultSkeleton() {
  return (
    <div
      aria-hidden="true"
      className="flex animate-pulse gap-3 rounded-2xl border border-slate-200 bg-white p-3"
    >
      <div className="size-14 rounded-full bg-slate-100" />
      <div className="flex flex-1 flex-col gap-2 pt-1">
        <div className="h-4 w-36 rounded bg-slate-100" />
        <div className="h-3 w-20 rounded bg-slate-100" />
        <div className="h-3 w-44 rounded bg-slate-100" />
      </div>
      <div className="size-[88px] rounded-xl bg-slate-100" />
    </div>
  )
}
