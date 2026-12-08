package com.servify.auth.token;

import java.time.Duration;

/**
 * Par de tokens recém-emitido. O refresh token está em texto puro só aqui,
 * para ser enviado ao cliente; no banco fica apenas o hash.
 */
public record IssuedTokens(
        String accessToken,
        Duration accessTokenTtl,
        String refreshToken,
        Duration refreshTokenTtl) {
}
