/** RN08: mesmas regras do backend, para avisar antes do envio. */
export const ACCEPTED_IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/webp']
export const MAX_IMAGE_BYTES = 5 * 1024 * 1024

const startsWith = (bytes: Uint8Array, signature: number[], offset = 0) =>
  signature.every((byte, i) => bytes[offset + i] === byte)

/** Confere o formato pelos primeiros bytes do arquivo, como o backend (a extensão pode mentir). */
async function hasImageSignature(file: File) {
  const bytes = new Uint8Array(await file.slice(0, 12).arrayBuffer())
  const jpeg = startsWith(bytes, [0xff, 0xd8, 0xff])
  const png = startsWith(bytes, [0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a])
  const webp =
    startsWith(bytes, [0x52, 0x49, 0x46, 0x46]) && startsWith(bytes, [0x57, 0x45, 0x42, 0x50], 8)
  return jpeg || png || webp
}

export async function imageError(file: File): Promise<string | null> {
  if (!ACCEPTED_IMAGE_TYPES.includes(file.type) || !(await hasImageSignature(file))) {
    return 'Formato inválido. Use JPEG, PNG ou WEBP.'
  }
  if (file.size > MAX_IMAGE_BYTES) return 'Cada imagem deve ter no máximo 5 MB.'
  return null
}
