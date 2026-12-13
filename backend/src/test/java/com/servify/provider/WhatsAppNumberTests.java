package com.servify.provider;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class WhatsAppNumberTests {

    @ParameterizedTest
    @ValueSource(strings = {"(51) 99999-8888", "51999998888", "+55 51 99999-8888", "5551999998888"})
    void aceitaFormatosComuns(String input) {
        assertThat(WhatsAppNumber.normalize(input)).contains("+5551999998888");
    }

    @ParameterizedTest
    @ValueSource(strings = {"(51) 3333-4444", "9999-8888", "(05) 99999-8888", "+1 202 555 0100", ""})
    void recusaNumerosQueNaoSaoCelularBrasileiro(String input) {
        assertThat(WhatsAppNumber.normalize(input)).isEmpty();
    }
}
