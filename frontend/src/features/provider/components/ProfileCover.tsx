import backIcon from '../../../assets/icons/back.svg'
import shareIcon from '../../../assets/icons/share.svg'
import { OverlayButton } from '../../../components/ui/OverlayButton'
import { imageUrl as toSize } from '../../../lib/imageUrl'

type ProfileCoverProps = {
  /** Capa da publicação mais recente. Sem publicações, usa um fundo da marca. */
  imageUrl: string | null
  onBack?: () => void
  onShare?: () => void
  className?: string
}

export function ProfileCover({ imageUrl, onBack, onShare, className = '' }: ProfileCoverProps) {
  return (
    <div
      className={`from-brand-800 to-brand-500 relative overflow-hidden bg-linear-to-br ${className}`}
    >
      {imageUrl && (
        <img
          src={toSize(imageUrl, 'full')}
          alt=""
          className="absolute inset-0 size-full object-cover"
        />
      )}
      {onBack && (
        <OverlayButton
          icon={backIcon}
          label="Voltar"
          onClick={onBack}
          className="absolute top-4 left-4"
        />
      )}
      {onShare && (
        <OverlayButton
          icon={shareIcon}
          label="Compartilhar perfil"
          onClick={onShare}
          className="absolute top-4 right-4"
        />
      )}
    </div>
  )
}
