package com.servify.feed;

import com.servify.feed.dto.FeedItem;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Linha plana da consulta do feed; o JPQL não monta registros aninhados. */
public record FeedRow(
        UUID id,
        String description,
        String categoryName,
        BigDecimal priceMin,
        BigDecimal priceMax,
        String coverUrl,
        Long imageCount,
        Instant createdAt,
        Long likeCount,
        Long viewerLikes,
        String slug,
        String professionalName,
        String avatarUrl,
        String whatsapp,
        BigDecimal ratingAvg,
        Integer ratingCount) {

    FeedItem toItem() {
        return new FeedItem(id, description, categoryName, priceMin, priceMax, coverUrl, imageCount, createdAt,
                likeCount, viewerLikes > 0,
                new FeedItem.Provider(slug, professionalName, avatarUrl, whatsapp, ratingAvg, ratingCount));
    }
}
