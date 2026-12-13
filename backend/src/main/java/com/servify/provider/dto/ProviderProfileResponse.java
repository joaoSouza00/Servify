package com.servify.provider.dto;

import com.servify.category.Category;
import com.servify.provider.ProviderProfile;

/** {@code exists = false}: o prestador ainda não salvou o perfil; os campos vêm vazios. */
public record ProviderProfileResponse(
        boolean exists,
        String slug,
        String professionalName,
        Short categoryId,
        String categoryName,
        String city,
        String neighborhood,
        String whatsapp,
        String bio,
        String avatarUrl,
        boolean completed) {

    public static ProviderProfileResponse from(ProviderProfile profile) {
        Category category = profile.getCategory();
        return new ProviderProfileResponse(
                true,
                profile.getSlug(),
                profile.getProfessionalName(),
                category == null ? null : category.getId(),
                category == null ? null : category.getName(),
                profile.getCity(),
                profile.getNeighborhood(),
                profile.getWhatsapp(),
                profile.getBio(),
                profile.getAvatarUrl(),
                profile.isCompleted());
    }

    public static ProviderProfileResponse empty(String suggestedName) {
        return new ProviderProfileResponse(
                false, null, suggestedName, null, null, null, null, null, null, null, false);
    }
}
