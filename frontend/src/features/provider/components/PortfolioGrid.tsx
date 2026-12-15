import type { PostSummary } from '../types'

/** Grade do portfólio: 3 colunas no celular (tela 02) e 4 na web (tela 22). */
export function PortfolioGrid({ posts }: { posts: PostSummary[] }) {
  return (
    <ul className="grid grid-cols-3 gap-[5px] lg:grid-cols-4 lg:gap-4">
      {posts.map((post) => (
        <li key={post.id}>
          <img
            src={post.coverUrl}
            alt={post.description}
            title={post.description}
            loading="lazy"
            className="aspect-square w-full rounded-lg bg-slate-100 object-cover lg:rounded-xl"
          />
        </li>
      ))}
    </ul>
  )
}
