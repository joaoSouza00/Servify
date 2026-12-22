package com.servify.search;

import com.servify.provider.ProviderProfile;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

interface SearchRepository extends Repository<ProviderProfile, UUID> {

    String FILTERS = """
            FROM provider_profiles p
            JOIN categories c ON c.id = p.category_id
            JOIN users u ON u.id = p.user_id AND u.deleted_at IS NULL
            WHERE p.completed
              AND (:categoryId = 0 OR p.category_id = :categoryId)
              AND p.rating_avg >= :minRating
              AND (:location = ''
                   OR f_unaccent(lower(p.city)) LIKE f_unaccent(:location) ESCAPE '\\'
                   OR f_unaccent(lower(coalesce(p.neighborhood, ''))) LIKE f_unaccent(:location) ESCAPE '\\')
              AND (:q = ''
                   OR f_unaccent(lower(p.professional_name)) LIKE f_unaccent(:pattern) ESCAPE '\\'
                   OR f_unaccent(lower(coalesce(p.bio, ''))) LIKE f_unaccent(:pattern) ESCAPE '\\'
                   OR f_unaccent(lower(c.name)) LIKE f_unaccent(:pattern) ESCAPE '\\'
                   OR f_unaccent(lower(c.keywords)) LIKE f_unaccent(:pattern) ESCAPE '\\'
                   OR EXISTS (SELECT 1 FROM posts po
                              WHERE po.provider_id = p.user_id AND po.deleted_at IS NULL
                                AND f_unaccent(lower(po.description)) LIKE f_unaccent(:pattern) ESCAPE '\\'))
            """;

    /** RN05, RN19 e RN20. */
    @Query(nativeQuery = true,
            value = """
                    SELECT p.slug AS "slug",
                           p.professional_name AS "professionalName",
                           p.avatar_url AS "avatarUrl",
                           c.name AS "categoryName",
                           p.city AS "city",
                           p.neighborhood AS "neighborhood",
                           p.rating_avg AS "ratingAvg",
                           p.rating_count AS "ratingCount",
                           (SELECT pi.url FROM posts po
                            JOIN post_images pi ON pi.post_id = po.id AND pi.position = 0
                            WHERE po.provider_id = p.user_id AND po.deleted_at IS NULL
                            ORDER BY po.created_at DESC LIMIT 1) AS "coverUrl"
                    """ + FILTERS + """
                    ORDER BY p.rating_avg DESC, p.rating_count DESC, p.professional_name, p.user_id
                    """,
            countQuery = "SELECT count(*) " + FILTERS)
    Page<SearchRow> search(
            String q, String pattern, short categoryId, String location, BigDecimal minRating, Pageable pageable);
}
