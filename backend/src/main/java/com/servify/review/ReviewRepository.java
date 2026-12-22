package com.servify.review;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface ReviewRepository extends JpaRepository<Review, UUID> {

    boolean existsByClientIdAndProviderUserId(UUID clientId, UUID providerId);

    @EntityGraph(attributePaths = "client")
    Optional<Review> findByClientIdAndProviderUserId(UUID clientId, UUID providerId);

    @EntityGraph(attributePaths = {"client", "provider"})
    Optional<Review> findWithClientById(UUID id);

    /** Só prestadores com conta ativa: o link para o perfil de uma conta excluída daria 404. */
    @EntityGraph(attributePaths = "provider")
    @Query("""
            select r from Review r
            where r.client.id = :clientId
              and exists (select u.id from User u where u.id = r.provider.userId and u.deletedAt is null)
            order by r.createdAt desc, r.id desc
            """)
    Page<Review> findByClient(UUID clientId, Pageable pageable);

    @EntityGraph(attributePaths = "client")
    Page<Review> findByProviderUserIdOrderByCreatedAtDescIdDesc(UUID providerId, Pageable pageable);

    /** Cada linha é [nota, quantidade]; notas sem avaliação não aparecem. */
    @Query("select r.rating, count(r) from Review r where r.provider.userId = :providerId group by r.rating")
    List<Object[]> countByRating(UUID providerId);

    /** RN16: recalcula a partir da tabela de avaliações, que é a fonte da verdade (modelo-dados.md, seção 5). */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(nativeQuery = true, value = """
            UPDATE provider_profiles p
            SET rating_avg   = COALESCE(s.avg, 0),
                rating_count = s.cnt
            FROM (SELECT ROUND(AVG(rating)::numeric, 1) AS avg, COUNT(*) AS cnt
                  FROM reviews WHERE provider_id = :providerId) s
            WHERE p.user_id = :providerId
            """)
    void recalculateRating(UUID providerId);
}
