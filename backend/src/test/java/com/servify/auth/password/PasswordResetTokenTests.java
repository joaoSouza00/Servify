package com.servify.auth.password;

import static org.assertj.core.api.Assertions.assertThat;

import com.servify.user.Role;
import com.servify.user.User;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class PasswordResetTokenTests {

    private static final Instant CREATED = Instant.parse("2026-12-21T12:00:00Z");
    private static final Duration TTL = Duration.ofMinutes(30);

    private final User user = new User("Ana", "ana@email.com", "hash", Role.CLIENT);

    @Test
    void valeDentroDoPrazo() {
        PasswordResetToken token = new PasswordResetToken(user, "h", CREATED.plus(TTL));

        assertThat(token.isUsable(CREATED.plus(Duration.ofMinutes(29)))).isTrue();
    }

    @Test
    void venceAos30Minutos() {
        PasswordResetToken token = new PasswordResetToken(user, "h", CREATED.plus(TTL));

        assertThat(token.isUsable(CREATED.plus(TTL))).isFalse();
    }

    @Test
    void naoValeDepoisDeUsado() {
        PasswordResetToken token = new PasswordResetToken(user, "h", CREATED.plus(TTL));
        token.markUsed(CREATED.plus(Duration.ofMinutes(1)));

        assertThat(token.isUsable(CREATED.plus(Duration.ofMinutes(2)))).isFalse();
    }
}
