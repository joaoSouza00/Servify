package com.servify.auth;

import java.time.Duration;
import org.springframework.http.ResponseCookie;

/**
 * Cookie do refresh token (ADR-002): HttpOnly (o JavaScript não lê),
 * Secure (só HTTPS; o navegador abre exceção para localhost) e
 * SameSite=Strict (não é enviado por outros sites, o que bloqueia CSRF).
 * O path restrito faz o cookie ir só para os endpoints de autenticação.
 */
final class RefreshTokenCookie {

    static final String NAME = "refresh_token";
    private static final String PATH = "/api/auth";

    private RefreshTokenCookie() {
    }

    static ResponseCookie of(String refreshToken, Duration ttl) {
        return base(refreshToken).maxAge(ttl).build();
    }

    /** Cookie vazio com validade zero: o navegador apaga o cookie atual. */
    static ResponseCookie cleared() {
        return base("").maxAge(Duration.ZERO).build();
    }

    private static ResponseCookie.ResponseCookieBuilder base(String value) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path(PATH);
    }
}
