package com.servify.search.dto;

import java.math.BigDecimal;

/** Card do resultado da busca (tela 03). A capa é a da publicação mais recente, se houver. */
public record ProviderSearchResult(
        String slug,
        String professionalName,
        String avatarUrl,
        String categoryName,
        String city,
        String neighborhood,
        BigDecimal ratingAvg,
        int ratingCount,
        String coverUrl) {
}
