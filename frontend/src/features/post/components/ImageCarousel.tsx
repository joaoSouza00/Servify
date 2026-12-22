import { useRef, useState, type ReactNode } from 'react'
import { imageUrl } from '../../../lib/imageUrl'

type ImageCarouselProps = {
  images: { position: number; url: string }[]
  alt: string
  /** Botões sobrepostos (voltar, compartilhar). */
  children?: ReactNode
  className?: string
}

/** Fotos da publicação, deslizando para o lado, com o contador "1/3" (tela 11). */
export function ImageCarousel({ images, alt, children, className = '' }: ImageCarouselProps) {
  const track = useRef<HTMLDivElement>(null)
  const [current, setCurrent] = useState(0)

  function handleScroll() {
    const node = track.current
    if (!node) return
    setCurrent(Math.round(node.scrollLeft / node.clientWidth))
  }

  function goTo(index: number) {
    const node = track.current
    if (!node) return
    node.scrollTo({ left: index * node.clientWidth, behavior: 'smooth' })
  }

  return (
    <div className={`relative overflow-hidden bg-slate-100 ${className}`}>
      <div
        ref={track}
        onScroll={handleScroll}
        className="flex size-full snap-x snap-mandatory [scrollbar-width:none] overflow-x-auto"
      >
        {images.map((image, index) => (
          <img
            key={image.position}
            src={imageUrl(image.url, 'full')}
            alt={images.length > 1 ? `${alt} (foto ${index + 1} de ${images.length})` : alt}
            className="size-full shrink-0 snap-center object-cover"
          />
        ))}
      </div>
      {children}
      {images.length > 1 && (
        <>
          <span className="absolute right-3 bottom-3 rounded-full bg-slate-900/70 px-2.5 py-1 text-xs font-medium text-white">
            {current + 1}/{images.length}
          </span>
          <div className="absolute inset-x-0 bottom-4 hidden justify-center gap-1.5 lg:flex">
            {images.map((image, index) => (
              <button
                key={image.position}
                type="button"
                aria-label={`Ver foto ${index + 1}`}
                aria-current={index === current}
                onClick={() => goTo(index)}
                className={`size-2 rounded-full ${index === current ? 'bg-white' : 'bg-white/50'}`}
              />
            ))}
          </div>
        </>
      )}
    </div>
  )
}
