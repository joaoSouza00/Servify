import { useEffect, useId, useMemo, useState, type KeyboardEvent, type Ref } from 'react'
import categoryIcon from '../../../assets/icons/category.svg'
import xIcon from '../../../assets/icons/x.svg'
import { Icon } from '../../../components/ui/Icon'
import { isOthers, matchCategories, type CategoryMatch } from '../categories'
import type { Category } from '../types'

type CategoryComboboxProps = {
  label: string
  categories: Category[]
  value: number | null
  onChange: (categoryId: number | null) => void
  onBlur?: () => void
  error?: string
  hint?: string
  placeholder?: string
  ref?: Ref<HTMLInputElement>
}

/** Campo de profissão com busca enquanto se digita (RN23). */
export function CategoryCombobox({
  label,
  categories,
  value,
  onChange,
  onBlur,
  error,
  hint,
  placeholder = 'Digite para buscar',
  ref,
}: CategoryComboboxProps) {
  const id = useId()
  const listId = `${id}-list`
  const messageId = `${id}-message`
  const selected = categories.find((category) => category.id === value) ?? null
  const [query, setQuery] = useState<string | null>(null)
  const [open, setOpen] = useState(false)
  const [active, setActive] = useState(0)

  const matches = useMemo(() => matchCategories(categories, query ?? ''), [categories, query])
  const others = categories.find(isOthers)
  const options: CategoryMatch[] =
    matches.length > 0 ? matches : others ? [{ category: others }] : []
  const text = query ?? selected?.name ?? ''
  const optionId = (index: number) => `${id}-option-${index}`
  const message = error ?? hint

  useEffect(() => {
    if (open) document.getElementById(optionId(active))?.scrollIntoView({ block: 'nearest' })
  })

  function choose(category: Category) {
    onChange(category.id)
    setQuery(null)
    setOpen(false)
  }

  function close() {
    setQuery(null)
    setOpen(false)
  }

  function handleKeyDown(event: KeyboardEvent<HTMLInputElement>) {
    if (event.key === 'ArrowDown') {
      event.preventDefault()
      if (!open) setOpen(true)
      else setActive((index) => Math.min(index + 1, options.length - 1))
    } else if (event.key === 'ArrowUp') {
      event.preventDefault()
      setActive((index) => Math.max(index - 1, 0))
    } else if (event.key === 'Enter' && open && options[active]) {
      event.preventDefault()
      choose(options[active].category)
    } else if (event.key === 'Escape' && open) {
      event.preventDefault()
      close()
    }
  }

  return (
    <div className="relative flex w-full min-w-0 flex-col gap-1">
      <label htmlFor={id} className="text-xs font-medium text-slate-900">
        {label}
      </label>
      <div
        className={`flex h-12 items-center gap-2 rounded-xl border bg-white px-3.5 transition-colors focus-within:border-[1.5px] ${
          error
            ? 'border-red-600 text-red-600 focus-within:border-red-600'
            : 'focus-within:border-brand-700 border-slate-200 text-slate-500'
        }`}
      >
        <Icon src={categoryIcon} size={20} />
        <input
          ref={ref}
          id={id}
          role="combobox"
          aria-expanded={open}
          aria-controls={listId}
          aria-autocomplete="list"
          aria-activedescendant={open && options.length > 0 ? optionId(active) : undefined}
          aria-invalid={error ? true : undefined}
          aria-describedby={message ? messageId : undefined}
          autoComplete="off"
          placeholder={placeholder}
          value={text}
          onChange={(event) => {
            setQuery(event.target.value)
            setOpen(true)
            setActive(0)
            if (!event.target.value.trim()) onChange(null)
          }}
          onFocus={() => setOpen(true)}
          onClick={() => setOpen(true)}
          onBlur={() => {
            close()
            onBlur?.()
          }}
          onKeyDown={handleKeyDown}
          className="min-w-0 flex-1 bg-transparent text-sm text-slate-900 outline-none placeholder:text-slate-500"
        />
        {text && (
          <button
            type="button"
            aria-label="Limpar profissão"
            onMouseDown={(event) => event.preventDefault()}
            onClick={() => {
              onChange(null)
              setQuery('')
              setOpen(true)
              setActive(0)
            }}
            className="-m-1 rounded-full p-1 text-slate-500 hover:bg-slate-100"
          >
            <Icon src={xIcon} size={16} />
          </button>
        )}
      </div>
      {message && (
        <p id={messageId} className={`text-xs ${error ? 'text-red-600' : 'text-slate-500'}`}>
          {message}
        </p>
      )}
      {open && (
        <ul
          id={listId}
          role="listbox"
          aria-label={label}
          className="absolute top-[72px] z-30 max-h-64 w-full overflow-y-auto rounded-xl border border-slate-200 bg-white py-1 shadow-lg"
        >
          {matches.length === 0 && (
            <li className="px-4 py-2 text-xs text-slate-500">
              Nenhuma profissão encontrada. Escolha Outros e conte o que você faz na descrição.
            </li>
          )}
          {options.map(({ category, keyword }, index) => (
            <li
              key={category.id}
              id={optionId(index)}
              role="option"
              aria-selected={category.id === value}
              onMouseDown={(event) => event.preventDefault()}
              onMouseEnter={() => setActive(index)}
              onClick={() => choose(category)}
              className={`flex cursor-pointer flex-col px-4 py-2.5 text-sm ${
                index === active ? 'bg-slate-100' : ''
              } ${category.id === value ? 'text-brand-700 font-semibold' : 'text-slate-900'}`}
            >
              {category.name}
              {keyword && <span className="text-xs font-normal text-slate-500">{keyword}</span>}
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}
