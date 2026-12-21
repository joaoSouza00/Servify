package com.servify.search;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Filtros da busca já normalizados. Filtro vazio vira valor neutro ("" ou 0) em vez de null:
 * o PostgreSQL não consegue inferir o tipo de um parâmetro nulo na consulta nativa.
 */
record SearchFilters(String q, String qPattern, short categoryId, String locationPattern, BigDecimal minRating) {

    static final int MAX_TEXT = 100;

    static SearchFilters of(String q, Short categoryId, String location, BigDecimal minRating) {
        String text = clean(q);
        String place = clean(location);
        return new SearchFilters(
                text,
                text.isEmpty() ? "" : likePattern(text),
                categoryId == null ? 0 : categoryId,
                place.isEmpty() ? "" : likePattern(place),
                minRating == null ? BigDecimal.ZERO : minRating.max(BigDecimal.ZERO).min(BigDecimal.valueOf(5)));
    }

    private static String clean(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        return trimmed.length() > MAX_TEXT ? trimmed.substring(0, MAX_TEXT) : trimmed;
    }

    /** "%termo%", com % e _ escapados para o usuário não montar curinga do LIKE sem querer. */
    static String likePattern(String text) {
        String escaped = text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
