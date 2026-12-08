import { Outlet } from 'react-router'

/**
 * Moldura das telas de acesso. No celular ocupa a tela toda (como no Figma);
 * em telas maiores vira um cartão centralizado (RNF10).
 */
export function AuthLayout() {
  return (
    <div className="min-h-svh bg-white sm:bg-slate-50 sm:py-10">
      <main className="mx-auto flex min-h-svh max-w-md flex-col bg-white sm:min-h-0 sm:rounded-3xl sm:border sm:border-slate-200 sm:shadow-sm">
        <Outlet />
      </main>
    </div>
  )
}
