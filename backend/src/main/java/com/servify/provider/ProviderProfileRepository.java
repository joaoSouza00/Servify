package com.servify.provider;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProviderProfileRepository extends JpaRepository<ProviderProfile, UUID> {

    boolean existsBySlugAndUserIdNot(String slug, UUID userId);
}
