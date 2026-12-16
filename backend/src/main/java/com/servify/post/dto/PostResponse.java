package com.servify.post.dto;

import com.servify.post.Post;
import com.servify.provider.ProviderProfile;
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

    public record Image(UUID id, int position, String url) {
    }

    public record Provider(
            UUID id,
            String slug,
            String professionalName,
            String avatarUrl,
            String whatsapp,
            BigDecimal ratingAvg,
            int ratingCount) {

        static Provider from(ProviderProfile profile) {
            return new Provider(
                    profile.getUserId(),
                    profile.getSlug(),
                    profile.getProfessionalName(),
                    profile.getAvatarUrl(),
                    profile.getWhatsapp(),
                    profile.getRatingAvg(),
                    profile.getRatingCount());
        }
    }

    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getDescription(),
                post.getCategory().getId(),
                post.getCategory().getName(),
                post.getPriceMin(),
                post.getPriceMax(),
                post.getImages().stream().map(i -> new Image(i.getId(), i.getPosition(), i.getUrl())).toList(),
                Provider.from(post.getProvider()),
                post.getCreatedAt());
    }
}
