/** Foto nova (com `file`) ou já salva na publicação (sem `file`; o id é o da imagem no backend). */
export type Photo = {
  id: string
  preview: string
  file?: File
}

/** Troca a foto sem mudar a posição dela. */
export function replacePhoto(photos: Photo[], id: string, next: Photo): Photo[] {
  return photos.map((photo) => (photo.id === id ? next : photo))
}

/** A primeira foto é a capa (RN08); as outras mantêm a ordem. */
export function moveToCover(photos: Photo[], id: string): Photo[] {
  const cover = photos.find((photo) => photo.id === id)
  return cover ? [cover, ...photos.filter((photo) => photo.id !== id)] : photos
}
