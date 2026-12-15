package com.servify.publicprofile.dto;

import com.servify.category.Category;
import com.servify.provider.ProviderProfile;
import java.math.BigDecimal;

/** Perfil público do prestador (RF09). Não inclui dados da conta, como o e-mail. */
public record PublicProfileResponse(
        String slug,
        String professionalName,
        String categoryName,
        String city,
        String neighborhood,
        String whatsapp,
        String bio,
        String avatarUrl,
        BigDecimal ratingAvg,
        int ratingCount,
        long postCount) {

    public static PublicProfileResponse from(ProviderProfile profile, long postCount) {
        Category category = profile.getCategory();
        return new PublicProfileResponse(
                profile.getSlug(),
                profile.getProfessionalName(),
                category == null ? null : category.getName(),
                profile.getCity(),
                profile.getNeighborhood(),
                profile.getWhatsapp(),
                profile.getBio(),
                profile.getAvatarUrl(),
                profile.getRatingAvg(),
                profile.getRatingCount(),
                postCount);
    }
}
