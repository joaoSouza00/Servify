import { Link } from 'react-router'
import shareIcon from '../../../assets/icons/share.svg'
import tagIcon from '../../../assets/icons/tag.svg'
import whatsappIcon from '../../../assets/icons/whatsapp.svg'
import { Avatar } from '../../../components/ui/Avatar'
import { Icon } from '../../../components/ui/Icon'
import { formatPriceRange } from '../../../lib/format'
import { whatsAppLink } from '../../../lib/whatsapp'
import { LikeButton } from '../../like/components/LikeButton'
import { RatingSummary } from '../../provider/components/RatingSummary'
import type { FeedItem } from '../types'
import { imageUrl } from '../../../lib/imageUrl'

type FeedCardProps = {
  item: FeedItem
  onShare: (path: string, title: string) => void
}

/** Card de publicação do feed (Figma: PostCard). */
export function FeedCard({ item, onShare }: FeedCardProps) {
  const { provider } = item
  const postUrl = `/publicacao/${item.id}`

  return (
    <article className="flex h-full flex-col gap-3 rounded-2xl border border-slate-200 bg-white p-3">
      <Link to={`/p/${provider.slug}`} className="flex items-center gap-3 rounded-xl">
        <Avatar src={provider.avatarUrl} name={provider.professionalName} />
        <span className="flex min-w-0 flex-col">
          <span className="truncate text-base font-semibold text-slate-900">
            {provider.professionalName}
          </span>
          <RatingSummary average={provider.ratingAvg} count={provider.ratingCount} compact />
        </span>
      </Link>

      <Link to={postUrl} className="block">
        <span className="relative block overflow-hidden rounded-xl bg-slate-100">
          <img
            src={imageUrl(item.coverUrl, 'card')}
            alt={item.description}
            loading="lazy"
            className="aspect-[3/2] w-full object-cover"
          />
          {item.imageCount > 1 && (
            <span className="absolute right-2 bottom-2 rounded-full bg-slate-900/70 px-2 py-0.5 text-xs font-medium text-white">
              {item.imageCount} fotos
            </span>
          )}
        </span>
      </Link>

      <div className="-my-1 flex items-center gap-1">
        <LikeButton
          postId={item.id}
          initial={{ count: item.likeCount, likedByMe: item.likedByMe }}
        />
        <button
          type="button"
          onClick={() => onShare(postUrl, `${provider.professionalName} no Servify`)}
          aria-label={`Compartilhar publicação de ${provider.professionalName}`}
          className="focus-visible:outline-brand-700 ml-auto flex size-10 items-center justify-center rounded-full text-slate-700 hover:bg-slate-100 focus-visible:outline-2"
        >
          <Icon src={shareIcon} size={20} />
        </button>
      </div>

      <Link to={postUrl} className="line-clamp-3 text-sm leading-5 text-slate-700">
        {item.description}
      </Link>

      <div className="mt-auto flex items-center justify-between gap-3">
        <span className="text-brand-700 flex min-w-0 items-center gap-1.5 text-base font-semibold">
          <Icon src={tagIcon} size={18} />
          <span className="truncate">{formatPriceRange(item.priceMin, item.priceMax)}</span>
        </span>
        {provider.whatsapp && (
          <a
            href={whatsAppLink(provider.whatsapp, provider.professionalName)}
            target="_blank"
            rel="noopener noreferrer"
            aria-label={`Chamar ${provider.professionalName} no WhatsApp`}
            className="bg-brand-700 hover:bg-brand-800 focus-visible:outline-brand-700 flex h-10 shrink-0 items-center gap-2 rounded-xl px-4 text-sm font-semibold text-white focus-visible:outline-2 focus-visible:outline-offset-2"
          >
            <Icon src={whatsappIcon} size={18} />
            WhatsApp
          </a>
        )}
      </div>
    </article>
  )
}

export function FeedCardSkeleton() {
  return (
    <div
      aria-hidden="true"
      className="flex animate-pulse flex-col gap-3 rounded-2xl border border-slate-200 bg-white p-3"
    >
      <div className="flex items-center gap-3">
        <div className="size-10 rounded-full bg-slate-100" />
        <div className="flex flex-col gap-2">
          <div className="h-3.5 w-32 rounded bg-slate-100" />
          <div className="h-3 w-16 rounded bg-slate-100" />
        </div>
      </div>
      <div className="aspect-[3/2] rounded-xl bg-slate-100" />
      <div className="h-3 w-11/12 rounded bg-slate-100" />
      <div className="h-3 w-2/3 rounded bg-slate-100" />
      <div className="flex justify-between">
        <div className="h-5 w-24 rounded bg-slate-100" />
        <div className="h-10 w-28 rounded-xl bg-slate-100" />
      </div>
    </div>
  )
}
