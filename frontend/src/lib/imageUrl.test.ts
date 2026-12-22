import { describe, expect, it } from 'vitest'
import { imageUrl } from './imageUrl'

const cloudinary = 'https://res.cloudinary.com/servify/image/upload/v1734/servify/posts/abc.jpg'

describe('imageUrl', () => {
  it('pede ao Cloudinary a miniatura do feed', () => {
    expect(imageUrl(cloudinary, 'thumb')).toBe(
      'https://res.cloudinary.com/servify/image/upload/c_fill,w_480,h_480,f_auto,q_auto/v1734/servify/posts/abc.jpg',
    )
  })

  it('usa um tamanho maior no detalhe', () => {
    expect(imageUrl(cloudinary, 'full')).toContain('/upload/c_limit,w_1600,f_auto,q_auto/v1734/')
  })

  it('não mexe em imagens salvas localmente', () => {
    expect(imageUrl('/uploads/posts/abc.jpg', 'thumb')).toBe('/uploads/posts/abc.jpg')
  })

  it('não mexe em prévias de arquivos escolhidos', () => {
    expect(imageUrl('blob:http://localhost:5173/123', 'avatar')).toBe(
      'blob:http://localhost:5173/123',
    )
  })
})
