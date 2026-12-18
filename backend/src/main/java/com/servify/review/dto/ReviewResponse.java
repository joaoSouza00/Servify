package com.servify.review.dto;

import java.time.Instant;
import java.util.UUID;

public record ReviewResponse(
        UUID id,
        int rating,
        String comment,
        String authorName,
        Instant createdAt,
        Instant updatedAt) {
}
