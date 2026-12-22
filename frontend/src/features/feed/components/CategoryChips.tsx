import { Link } from 'react-router'
import type { Category } from '../../provider/types'

type CategoryChipsProps = {
  categories: Category[]
  selected: number | null
  onSelect: (categoryId: number | null) => void
}

/**
 * Atalhos do feed para as profissões em destaque (Figma: Chip). As outras ficam na busca.
 * Rola na horizontal no celular.
 */
export function CategoryChips({ categories, selected, onSelect }: CategoryChipsProps) {
  const options = [{ id: null, name: 'Todas' }, ...categories.filter((c) => c.featured)]

  return (
    <div
      role="group"
      aria-label="Filtrar por categoria"
      className="flex [scrollbar-width:none] gap-2 overflow-x-auto px-4 py-1 lg:flex-wrap lg:overflow-visible lg:px-0"
    >
      {options.map((category) => {
        const active = category.id === selected
        return (
          <button
            key={category.id ?? 'todas'}
            type="button"
            aria-pressed={active}
            onClick={() => onSelect(category.id)}
            className={`h-9 shrink-0 rounded-full border px-4 text-sm font-medium transition-colors ${
              active
                ? 'border-brand-700 bg-brand-700 text-white'
                : 'border-slate-200 bg-white text-slate-700 hover:bg-slate-50'
            }`}
          >
            {category.name}
          </button>
        )
      })}
      <Link
        to="/buscar"
        className="text-brand-700 flex h-9 shrink-0 items-center rounded-full px-3 text-sm font-semibold hover:underline"
      >
        Mais profissões
      </Link>
    </div>
  )
}
