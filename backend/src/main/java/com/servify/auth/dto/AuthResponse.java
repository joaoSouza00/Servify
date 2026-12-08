package com.servify.auth.dto;

/**
 * Resposta de cadastro e login. O refresh token não aparece aqui:
 * ele vai num cookie HttpOnly, inacessível ao JavaScript (ADR-002).
 *
 * @param expiresIn validade do access token, em segundos
 */
public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserResponse user) {

    public static AuthResponse bearer(String accessToken, long expiresIn, UserResponse user) {
        return new AuthResponse(accessToken, "Bearer", expiresIn, user);
    }
}
