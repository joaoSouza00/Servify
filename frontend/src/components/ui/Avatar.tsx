import userIcon from '../../assets/icons/user.svg'
import { Icon } from './Icon'
import { imageUrl } from '../../lib/imageUrl'

type AvatarProps = {
  src: string | null
  name: string
  /** Classes de tamanho e borda, ex.: "size-10". */
  className?: string
  iconSize?: number
}

/** Foto do prestador, com um ícone no lugar quando ainda não há foto. */
export function Avatar({ src, name, className = 'size-10', iconSize = 20 }: AvatarProps) {
  return (
    <span
      className={`block shrink-0 overflow-hidden rounded-full bg-slate-200 text-slate-500 ${className}`}
    >
      {src ? (
        <img
          src={imageUrl(src, 'avatar')}
          alt={`Foto de ${name}`}
          className="size-full object-cover"
        />
      ) : (
        <span className="flex size-full items-center justify-center">
          <Icon src={userIcon} size={iconSize} />
        </span>
      )}
    </span>
  )
}
