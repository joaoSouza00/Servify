package com.servify.feed.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Card do feed (US07): capa, resumo da publicação e dados do prestador para contato. */
public record FeedItem(
        UUID id,
        String description,
        String categoryName,
        BigDecimal priceMin,
        BigDecimal priceMax,
        String coverUrl,
        long imageCount,
        Instant createdAt,
        long likeCount,
        boolean likedByMe,
        Provider provider) {

    public record Provider(
            String slug,
            String professionalName,
            String avatarUrl,
            String whatsapp,
            BigDecimal ratingAvg,
            int ratingCount) {
    }
}
