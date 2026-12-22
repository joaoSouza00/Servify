import type { Category } from './types'

export type CategoryMatch = {
  category: Category
  /** Sinônimo que fez a profissão aparecer, quando o nome não bate. */
  keyword?: string
}

const OTHERS_SLUG = 'outros'

export const normalize = (text: string) =>
  text
    .normalize('NFD')
    .replace(/\p{Diacritic}/gu, '')
    .toLowerCase()
    .trim()

const byName = (a: Category, b: Category) => {
  if (a.slug === OTHERS_SLUG) return 1
  if (b.slug === OTHERS_SLUG) return -1
  return a.name.localeCompare(b.name, 'pt-BR')
}

export const isOthers = (category: Category) => category.slug === OTHERS_SLUG

/**
 * Profissões que combinam com o texto digitado, sem diferenciar acentos (RN23).
 * O nome vem antes dos sinônimos, e quem começa com o texto vem antes de quem só contém.
 */
export function matchCategories(categories: Category[], query: string): CategoryMatch[] {
  const q = normalize(query)
  if (!q) return [...categories].sort(byName).map((category) => ({ category }))

  const scored: { match: CategoryMatch; score: number }[] = []
  for (const category of categories) {
    const name = normalize(category.name)
    if (name.startsWith(q)) {
      scored.push({ match: { category }, score: 0 })
    } else if (name.split(/[\s-]+/).some((word) => word.startsWith(q))) {
      scored.push({ match: { category }, score: 1 })
    } else if (name.includes(q)) {
      scored.push({ match: { category }, score: 2 })
    } else {
      const keyword = category.keywords
        .split(',')
        .map((k) => k.trim())
        .find((k) => normalize(k).includes(q))
      if (keyword) scored.push({ match: { category, keyword }, score: 3 })
    }
  }
  return scored
    .sort((a, b) => a.score - b.score || byName(a.match.category, b.match.category))
    .map((item) => item.match)
}
