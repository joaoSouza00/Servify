package com.servify.search;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class SearchFiltersTests {

    @Test
    void normalizaEspacosEMaiusculas() {
        SearchFilters filters = SearchFilters.of("  Pintor   de PAREDE ", null, " Porto  Alegre", null);

        assertThat(filters.q()).isEqualTo("pintor de parede");
        assertThat(filters.qPattern()).isEqualTo("%pintor de parede%");
        assertThat(filters.locationPattern()).isEqualTo("%porto alegre%");
    }

    @Test
    void filtroVazioViraValorNeutro() {
        SearchFilters filters = SearchFilters.of(null, null, "   ", null);

        assertThat(filters.q()).isEmpty();
        assertThat(filters.qPattern()).isEmpty();
        assertThat(filters.locationPattern()).isEmpty();
        assertThat(filters.categoryId()).isZero();
        assertThat(filters.minRating()).isEqualByComparingTo("0");
    }

    @Test
    void escapaOsCuringasDoLike() {
        assertThat(SearchFilters.likePattern("100%_ok\\")).isEqualTo("%100\\%\\_ok\\\\%");
    }

    @Test
    void notaMinimaFicaEntre0e5() {
        assertThat(SearchFilters.of(null, null, null, new BigDecimal("9")).minRating()).isEqualByComparingTo("5");
        assertThat(SearchFilters.of(null, null, null, new BigDecimal("-1")).minRating()).isEqualByComparingTo("0");
    }

    @Test
    void textoMuitoLongoECortado() {
        assertThat(SearchFilters.of("a".repeat(300), null, null, null).q()).hasSize(SearchFilters.MAX_TEXT);
    }
}
