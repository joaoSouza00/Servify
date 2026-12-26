import type { ReactNode } from 'react'
import { PublicHeader } from '../../../components/PublicHeader'
import { TopBar } from '../../../components/ui/TopBar'

type PostEditorLayoutProps = {
  title: string
  backTo?: string
  children: ReactNode
}

/** Mesma moldura do detalhe da publicação (tela 11). */
export function PostEditorLayout({ title, backTo, children }: PostEditorLayoutProps) {
  return (
    <div className="flex min-h-svh flex-col bg-white lg:bg-slate-50">
      <PublicHeader />
      <main className="flex flex-1 flex-col">
        <div className="mx-auto w-full max-w-[1200px] lg:px-2 lg:pt-4">
          <TopBar title={title} backTo={backTo} />
        </div>
        {children}
      </main>
    </div>
  )
}
