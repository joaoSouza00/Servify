/** Bolinha com a quantidade de mensagens não lidas. Some quando não há nenhuma. */
export function UnreadBadge({ count, className = '' }: { count: number; className?: string }) {
  if (count <= 0) return null
  return (
    <span
      className={`flex h-[18px] min-w-[18px] items-center justify-center rounded-full bg-red-600 px-1 text-[10px] leading-none font-semibold text-white ${className}`}
    >
      <span className="sr-only">Mensagens não lidas: </span>
      {count > 99 ? '99+' : count}
    </span>
  )
}
