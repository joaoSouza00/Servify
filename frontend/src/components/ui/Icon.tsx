import type { CSSProperties } from 'react'

type IconProps = {
  /** SVG importado de src/assets/icons. */
  src: string
  size: number
  className?: string
}

/**
 * Ícone do design system. O SVG é usado como máscara, então a cor vem do
 * `color` do CSS (ex.: `text-brand-700`). Assim o mesmo arquivo serve
 * para todos os estados (normal, selecionado, erro).
 */
export function Icon({ src, size, className = '' }: IconProps) {
  const style: CSSProperties = {
    width: size,
    height: size,
    maskImage: `url("${src}")`,
    WebkitMaskImage: `url("${src}")`,
    maskSize: '100% 100%',
    WebkitMaskSize: '100% 100%',
    maskRepeat: 'no-repeat',
    WebkitMaskRepeat: 'no-repeat',
  }
  return (
    <span
      aria-hidden="true"
      className={`inline-block shrink-0 bg-current ${className}`}
      style={style}
    />
  )
}
