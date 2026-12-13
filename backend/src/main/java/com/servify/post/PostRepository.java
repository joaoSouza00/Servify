package com.servify.post;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

interface PostRepository extends JpaRepository<Post, UUID> {

    @EntityGraph(attributePaths = {"images", "category", "provider"})
    Optional<Post> findByIdAndDeletedAtIsNull(UUID id);

    @EntityGraph(attributePaths = {"images", "category", "provider"})
    List<Post> findByProviderUserIdAndDeletedAtIsNullOrderByCreatedAtDesc(UUID providerId);
}
