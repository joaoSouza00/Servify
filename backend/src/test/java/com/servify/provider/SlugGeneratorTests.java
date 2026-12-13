package com.servify.provider;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SlugGeneratorTests {

    @ParameterizedTest
    @CsvSource({
            "Carlos Reformas, carlos-reformas",
            "João & Filhos Elétrica, joao-filhos-eletrica",
            "  --Pintura   Ágil!!  , pintura-agil",
    })
    void geraSlugSemAcentosNemSimbolos(String name, String expected) {
        assertThat(SlugGenerator.fromName(name)).isEqualTo(expected);
    }

    @Test
    void nomeSemLetrasViraPrestador() {
        assertThat(SlugGenerator.fromName("!!!")).isEqualTo("prestador");
    }
}
