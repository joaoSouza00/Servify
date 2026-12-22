/**
 * RNF09: o Cloudinary gera o tamanho certo a partir da URL (ADR-003).
 * f_auto e q_auto escolhem formato e qualidade conforme o navegador.
 */
const TRANSFORMS = {
  avatar: 'c_fill,g_face,w_192,h_192,f_auto,q_auto',
  thumb: 'c_fill,w_480,h_480,f_auto,q_auto',
  card: 'c_limit,w_800,f_auto,q_auto',
  full: 'c_limit,w_1600,f_auto,q_auto',
} as const

export type ImageSize = keyof typeof TRANSFORMS

const CLOUDINARY_UPLOAD = /^(https:\/\/res\.cloudinary\.com\/[^/]+\/image\/upload\/)(.+)$/

/** URLs que não são do Cloudinary (pasta local em dev, prévia de arquivo) voltam iguais. */
export function imageUrl(url: string, size: ImageSize): string {
  const match = CLOUDINARY_UPLOAD.exec(url)
  if (!match) return url
  return `${match[1]}${TRANSFORMS[size]}/${match[2]}`
}
