package com.servify.review;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AuthorNameTests {

    @Test
    void mostraPrimeiroNomeEInicialDoUltimoSobrenome() {
        assertThat(AuthorName.of("Diego Martins Souza", false)).isEqualTo("Diego S.");
        assertThat(AuthorName.of("  ana   maria ", false)).isEqualTo("ana M.");
    }

    @Test
    void nomeSimplesFicaComoEsta() {
        assertThat(AuthorName.of("Bruno", false)).isEqualTo("Bruno");
    }

    @Test
    void contaExcluidaViraUsuarioRemovido() {
        assertThat(AuthorName.of("Diego Souza", true)).isEqualTo("Usuário removido");
        assertThat(AuthorName.of(null, false)).isEqualTo("Usuário removido");
    }
}
