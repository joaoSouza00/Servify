package com.servify.feed;

import com.servify.post.Post;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

interface FeedRepository extends Repository<Post, UUID> {

    /** RN05: só prestadores com perfil completo e conta ativa; publicações excluídas ficam de fora (RN12). */
    @Query(value = """
            select new com.servify.feed.FeedRow(
                p.id, p.description, c.name, p.priceMin, p.priceMax, cover.url,
                (select count(i) from PostImage i where i.post = p), p.createdAt,
                pp.slug, pp.professionalName, pp.avatarUrl, pp.whatsapp, pp.ratingAvg, pp.ratingCount)
            from Post p
            join p.provider pp
            join p.category c
            join p.images cover
            where cover.position = 0
              and p.deletedAt is null
              and pp.completed = true
              and (:categoryId is null or c.id = :categoryId)
              and exists (select u.id from User u where u.id = pp.userId and u.deletedAt is null)
            order by p.createdAt desc, p.id desc
            """,
            countQuery = """
            select count(p)
            from Post p
            join p.provider pp
            where p.deletedAt is null
              and pp.completed = true
              and (:categoryId is null or p.category.id = :categoryId)
              and exists (select u.id from User u where u.id = pp.userId and u.deletedAt is null)
            """)
    Page<FeedRow> findFeed(Short categoryId, Pageable pageable);
}
