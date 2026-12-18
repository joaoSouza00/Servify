package com.servify.provider;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface ProviderProfileRepository extends JpaRepository<ProviderProfile, UUID> {

    boolean existsBySlugAndUserIdNot(String slug, UUID userId);

    /** Perfil acessível pelo link público: a conta do prestador não pode estar excluída. */
    @Query("""
            select p from ProviderProfile p left join fetch p.category
            where p.slug = :slug
              and exists (select u.id from User u where u.id = p.userId and u.deletedAt is null)
            """)
    Optional<ProviderProfile> findPublicBySlug(String slug);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from ProviderProfile p where p.userId = :userId")
    Optional<ProviderProfile> findByIdForUpdate(UUID userId);
}
