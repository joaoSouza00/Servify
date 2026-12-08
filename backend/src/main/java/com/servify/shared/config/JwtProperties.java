package com.servify.shared.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuração dos tokens (ADR-002), lida de {@code servify.security.jwt.*}.
 */
@ConfigurationProperties(prefix = "servify.security.jwt")
public record JwtProperties(
        String secret,
        String issuer,
        Duration accessTokenTtl,
        Duration refreshTokenTtl) {

    private static final int MIN_SECRET_LENGTH = 32;

    public JwtProperties {
        // Falha na inicialização em vez de rodar com uma chave fraca.
        if (secret == null || secret.length() < MIN_SECRET_LENGTH) {
            throw new IllegalStateException(
                    "JWT_SECRET deve ter pelo menos " + MIN_SECRET_LENGTH + " caracteres.");
        }
    }
}
