package com.servify.post;

import com.servify.post.dto.PostSummary;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface PostRepository extends JpaRepository<Post, UUID> {

    /** Detalhe público (RF14): some quando a publicação ou a conta do prestador foi excluída. */
    @EntityGraph(attributePaths = {"images", "category", "provider"})
    @Query("""
            select p from Post p
            where p.id = :id and p.deletedAt is null
              and exists (select u.id from User u where u.id = p.provider.userId and u.deletedAt is null)
            """)
    Optional<Post> findVisibleById(UUID id);

    @EntityGraph(attributePaths = {"images", "category", "provider"})
    List<Post> findByProviderUserIdAndDeletedAtIsNullOrderByCreatedAtDesc(UUID providerId);

    @Query(value = """
            select new com.servify.post.dto.PostSummary(p.id, p.description, i.url)
            from Post p join p.images i
            where p.provider.userId = :providerId and p.deletedAt is null and i.position = 0
            order by p.createdAt desc, p.id desc
            """,
            countQuery = """
            select count(p) from Post p
            where p.provider.userId = :providerId and p.deletedAt is null
            """)
    Page<PostSummary> findSummariesByProvider(UUID providerId, Pageable pageable);

    long countByProviderUserIdAndDeletedAtIsNull(UUID providerId);

    @EntityGraph(attributePaths = "images")
    List<Post> findByProviderUserIdAndDeletedAtIsNull(UUID providerId);
}
