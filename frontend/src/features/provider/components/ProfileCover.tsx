import backIcon from '../../../assets/icons/back.svg'
import shareIcon from '../../../assets/icons/share.svg'
import { Icon } from '../../../components/ui/Icon'

type ProfileCoverProps = {
  /** Capa da publicação mais recente. Sem publicações, usa um fundo da marca. */
  imageUrl: string | null
  onBack?: () => void
  onShare?: () => void
  className?: string
}

const iconButton =
  'focus-visible:outline-brand-700 flex size-10 items-center justify-center rounded-full bg-white text-slate-700 shadow-sm hover:bg-slate-50 focus-visible:outline-2'

export function ProfileCover({ imageUrl, onBack, onShare, className = '' }: ProfileCoverProps) {
  return (
    <div
      className={`from-brand-800 to-brand-500 relative overflow-hidden bg-linear-to-br ${className}`}
    >
      {imageUrl && (
        <img src={imageUrl} alt="" className="absolute inset-0 size-full object-cover" />
      )}
      {onBack && (
        <button
          type="button"
          onClick={onBack}
          aria-label="Voltar"
          className={`${iconButton} absolute top-4 left-4`}
        >
          <Icon src={backIcon} size={20} />
        </button>
      )}
      {onShare && (
        <button
          type="button"
          onClick={onShare}
          aria-label="Compartilhar perfil"
          className={`${iconButton} absolute top-4 right-4`}
        >
          <Icon src={shareIcon} size={20} />
        </button>
      )}
    </div>
  )
}
