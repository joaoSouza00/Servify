/** Marca do Servify (Figma: Logo). */
export function Logo() {
  return (
    <div className="flex items-center gap-2">
      <span
        aria-hidden="true"
        className="bg-brand-700 flex size-9 items-center justify-center rounded-lg text-[26px] leading-8 font-bold tracking-[-0.02em] text-white"
      >
        S
      </span>
      <span className="text-brand-700 text-[26px] leading-8 font-bold tracking-[-0.02em]">
        Servify
      </span>
    </div>
  )
}
