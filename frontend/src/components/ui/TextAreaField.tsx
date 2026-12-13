import { useId, type Ref, type TextareaHTMLAttributes } from 'react'

type TextAreaFieldProps = TextareaHTMLAttributes<HTMLTextAreaElement> & {
  label: string
  maxLength: number
  length: number
  error?: string
  ref?: Ref<HTMLTextAreaElement>
}

/** Campo de texto longo com contador (Figma: TextArea). */
export function TextAreaField({
  label,
  maxLength,
  length,
  error,
  id,
  ref,
  ...props
}: TextAreaFieldProps) {
  const generatedId = useId()
  const fieldId = id ?? generatedId
  const messageId = `${fieldId}-message`

  return (
    <div className="flex w-full flex-col gap-1">
      <label htmlFor={fieldId} className="text-xs font-medium text-slate-900">
        {label}
      </label>
      <div
        className={`flex h-26 flex-col rounded-xl border bg-white px-3.5 pt-3 pb-2.5 transition-colors focus-within:border-[1.5px] ${
          error
            ? 'border-red-600 focus-within:border-red-600'
            : 'focus-within:border-brand-700 border-slate-200'
        }`}
      >
        <textarea
          ref={ref}
          id={fieldId}
          maxLength={maxLength}
          aria-invalid={error ? true : undefined}
          aria-describedby={error ? messageId : undefined}
          className="min-h-0 flex-1 resize-none bg-transparent text-sm text-slate-900 outline-none placeholder:text-slate-500"
          {...props}
        />
        <span className="text-right text-xs text-slate-500">
          {length}/{maxLength}
        </span>
      </div>
      {error && (
        <p id={messageId} className="text-xs text-red-600">
          {error}
        </p>
      )}
    </div>
  )
}
