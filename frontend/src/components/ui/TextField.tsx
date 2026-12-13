import { useId, type InputHTMLAttributes, type Ref } from 'react'
import { Icon } from './Icon'

type TextFieldProps = InputHTMLAttributes<HTMLInputElement> & {
  label: string
  icon?: string
  error?: string
  /** Texto de ajuda exibido abaixo do campo quando não há erro. */
  hint?: string
  ref?: Ref<HTMLInputElement>
}

/** Campo de formulário com rótulo e ícone (Figma: Input). */
export function TextField({ label, icon, error, hint, id, ref, ...props }: TextFieldProps) {
  const generatedId = useId()
  const inputId = id ?? generatedId
  const messageId = `${inputId}-message`
  const message = error ?? hint

  return (
    <div className="flex w-full min-w-0 flex-col gap-1">
      <label htmlFor={inputId} className="text-xs font-medium text-slate-900">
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
        <input
          ref={ref}
          id={inputId}
          aria-invalid={error ? true : undefined}
          aria-describedby={message ? messageId : undefined}
          className="min-w-0 flex-1 bg-transparent text-sm text-slate-900 outline-none placeholder:text-slate-500"
          {...props}
        />
      </div>
      {message && (
        <p id={messageId} className={`text-xs ${error ? 'text-red-600' : 'text-slate-500'}`}>
          {message}
        </p>
      )}
    </div>
  )
}
