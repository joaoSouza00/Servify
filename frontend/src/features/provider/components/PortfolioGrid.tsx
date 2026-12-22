import { Link } from 'react-router'
import type { PostSummary } from '../types'
import { imageUrl } from '../../../lib/imageUrl'

/** Grade do portfólio: 3 colunas no celular (tela 02) e 4 na web (tela 22). */
export function PortfolioGrid({ posts }: { posts: PostSummary[] }) {
  return (
    <ul className="grid grid-cols-3 gap-[5px] lg:grid-cols-4 lg:gap-4">
      {posts.map((post) => (
        <li key={post.id}>
          <Link
            to={`/publicacao/${post.id}`}
            className="focus-visible:outline-brand-700 block rounded-lg focus-visible:outline-2 focus-visible:outline-offset-2 lg:rounded-xl"
          >
            <img
              src={imageUrl(post.coverUrl, 'thumb')}
              alt={post.description}
              title={post.description}
              loading="lazy"
              className="aspect-square w-full rounded-lg bg-slate-100 object-cover transition-opacity hover:opacity-90 lg:rounded-xl"
            />
          </Link>
        </li>
      ))}
    </ul>
  )
}
