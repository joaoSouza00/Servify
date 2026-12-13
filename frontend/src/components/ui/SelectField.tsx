import { useId, type Ref, type SelectHTMLAttributes } from 'react'
import { Icon } from './Icon'

type SelectFieldProps = SelectHTMLAttributes<HTMLSelectElement> & {
  label: string
  icon?: string
  error?: string
  placeholder: string
  options: { value: string; label: string }[]
  ref?: Ref<HTMLSelectElement>
}

export function SelectField({
  label,
  icon,
  error,
  placeholder,
  options,
  id,
  ref,
  ...props
}: SelectFieldProps) {
  const generatedId = useId()
  const selectId = id ?? generatedId
  const messageId = `${selectId}-message`

  return (
    <div className="flex w-full flex-col gap-1">
      <label htmlFor={selectId} className="text-xs font-medium text-slate-900">
        {label}
      </label>
      <div
        className={`flex h-12 items-center gap-2 rounded-xl border bg-white px-3.5 transition-colors focus-within:border-[1.5px] ${
          error
            ? 'border-red-600 text-red-600 focus-within:border-red-600'
            : 'focus-within:border-brand-700 border-slate-200 text-slate-500'
        }`}
      >
        {icon && <Icon src={icon} size={20} />}
        <select
          ref={ref}
          id={selectId}
          aria-invalid={error ? true : undefined}
          aria-describedby={error ? messageId : undefined}
          className="min-w-0 flex-1 cursor-pointer bg-transparent text-sm text-slate-900 outline-none invalid:text-slate-500"
          required
          {...props}
        >
          <option value="" disabled>
            {placeholder}
          </option>
          {options.map((option) => (
            <option key={option.value} value={option.value}>
              {option.label}
            </option>
          ))}
        </select>
      </div>
      {error && (
        <p id={messageId} className="text-xs text-red-600">
          {error}
        </p>
      )}
    </div>
  )
}
