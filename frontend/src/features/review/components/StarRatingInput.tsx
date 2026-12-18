import { useId, useState } from 'react'
import starIcon from '../../../assets/icons/star.svg'
import { Icon } from '../../../components/ui/Icon'

const RATING_LABELS = ['', 'Ruim', 'Regular', 'Bom', 'Muito bom', 'Excelente']

type StarRatingInputProps = {
  value: number
  onChange: (value: number) => void
}

/** Escolha da nota (tela 16). São radios de verdade, então teclado e leitor de tela funcionam. */
export function StarRatingInput({ value, onChange }: StarRatingInputProps) {
  const name = useId()
  const [hover, setHover] = useState(0)
  const shown = hover || value

  return (
    <fieldset className="flex flex-col items-center gap-3">
      <legend className="sr-only">Nota de 1 a 5</legend>
      <div className="flex gap-3" onMouseLeave={() => setHover(0)}>
        {[1, 2, 3, 4, 5].map((n) => (
          <label
            key={n}
            onMouseEnter={() => setHover(n)}
            className="has-focus-visible:outline-brand-700 cursor-pointer rounded-md has-focus-visible:outline-2 has-focus-visible:outline-offset-2"
          >
            <input
              type="radio"
              name={name}
              value={n}
              checked={value === n}
              onChange={() => onChange(n)}
              className="sr-only"
            />
            <span className="sr-only">
              {n} {n === 1 ? 'estrela' : 'estrelas'}: {RATING_LABELS[n]}
            </span>
            <Icon
              src={starIcon}
              size={36}
              className={n <= shown ? 'text-amber-400' : 'text-slate-200'}
            />
          </label>
        ))}
      </div>
      <p className="text-brand-700 h-5 text-sm font-semibold" aria-live="polite">
        {RATING_LABELS[shown]}
      </p>
    </fieldset>
  )
}
