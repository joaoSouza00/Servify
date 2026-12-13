package com.servify.auth;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Teste de unidade: a janela de 15 minutos é verificada avançando um relógio falso. */
class LoginAttemptServiceTests {

    private static final String EMAIL = "ana@teste.com";

    private MutableClock clock;
    private LoginAttemptService service;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-12-13T12:00:00Z"));
        service = new LoginAttemptService(clock);
    }

    @Test
    void permiteAteQuatroFalhas() {
        failTimes(4);
        assertThatCode(() -> service.checkAllowed(EMAIL)).doesNotThrowAnyException();
    }

    @Test
    void bloqueiaNaQuintaFalha() {
        failTimes(5);
        assertThatThrownBy(() -> service.checkAllowed(EMAIL))
                .isInstanceOf(TooManyLoginAttemptsException.class)
                .hasMessageContaining("15 minutos");
    }

    @Test
    void liberaQuandoAPrimeiraFalhaSaiDaJanela() {
        failTimes(1);
        clock.advance(Duration.ofMinutes(5));
        failTimes(4);

        clock.advance(Duration.ofMinutes(10)); // a primeira falha completa 15 minutos
        assertThatCode(() -> service.checkAllowed(EMAIL)).doesNotThrowAnyException();
    }

    @Test
    void resetZeraOContador() {
        failTimes(5);
        service.reset(EMAIL);
        assertThatCode(() -> service.checkAllowed(EMAIL)).doesNotThrowAnyException();
    }

    @Test
    void contaCadaEmailSeparadamente() {
        failTimes(5);
        assertThatCode(() -> service.checkAllowed("outro@teste.com")).doesNotThrowAnyException();
    }

    private void failTimes(int times) {
        for (int i = 0; i < times; i++) {
            service.registerFailure(EMAIL);
        }
    }

    /** Relógio que o teste controla. */
    private static final class MutableClock extends Clock {

        private Instant now;

        MutableClock(Instant start) {
            this.now = start;
        }

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
