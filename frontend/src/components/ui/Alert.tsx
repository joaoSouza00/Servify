type AlertProps = {
  tone: 'error' | 'success'
  children: string
}

export function Alert({ tone, children }: AlertProps) {
  return (
    <p
      role={tone === 'error' ? 'alert' : 'status'}
      className={`rounded-xl px-4 py-3 text-sm ${
        tone === 'error' ? 'bg-red-50 text-red-700' : 'bg-brand-50 text-brand-800'
      }`}
    >
      {children}
    </p>
  )
}
