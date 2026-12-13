package com.servify.post.dto;

import com.servify.post.Post;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PostResponse(
        UUID id,
        String description,
        Short categoryId,
        String categoryName,
        BigDecimal priceMin,
        BigDecimal priceMax,
        List<Image> images,
        Provider provider,
        Instant createdAt) {

    public record Image(int position, String url) {
    }

    public record Provider(String slug, String professionalName, String avatarUrl) {
    }

    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getDescription(),
                post.getCategory().getId(),
                post.getCategory().getName(),
                post.getPriceMin(),
                post.getPriceMax(),
                post.getImages().stream().map(i -> new Image(i.getPosition(), i.getUrl())).toList(),
                new Provider(
                        post.getProvider().getSlug(),
                        post.getProvider().getProfessionalName(),
                        post.getProvider().getAvatarUrl()),
                post.getCreatedAt());
    }
}
