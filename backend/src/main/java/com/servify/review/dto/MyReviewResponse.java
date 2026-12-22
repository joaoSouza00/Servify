package com.servify.review.dto;

import java.time.Instant;
import java.util.UUID;

/** Avaliação vista pelo próprio cliente em Minha conta, com o prestador avaliado. */
public record MyReviewResponse(
        UUID id,
        int rating,
        String comment,
        Instant createdAt,
        Instant updatedAt,
        Provider provider) {

    public record Provider(String slug, String professionalName, String avatarUrl) {
    }
}
