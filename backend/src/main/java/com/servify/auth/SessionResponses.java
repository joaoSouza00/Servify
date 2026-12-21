package com.servify.auth;

import com.servify.auth.dto.AuthResponse;
import com.servify.auth.dto.UserResponse;
import com.servify.auth.token.IssuedTokens;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

/** Monta a resposta de uma sessão nova: access token no corpo e refresh token no cookie. */
public final class SessionResponses {

    private SessionResponses() {
    }

    public static ResponseEntity<AuthResponse> withSession(
            ResponseEntity.BodyBuilder response, AuthService.AuthSession session) {
        IssuedTokens tokens = session.tokens();
        return response
                .header(HttpHeaders.SET_COOKIE,
                        RefreshTokenCookie.of(tokens.refreshToken(), tokens.refreshTokenTtl()).toString())
                .body(AuthResponse.bearer(
                        tokens.accessToken(),
                        tokens.accessTokenTtl().toSeconds(),
                        UserResponse.from(session.user())));
    }

    /** Resposta sem corpo que apaga o cookie do refresh token. */
    public static ResponseEntity<Void> ended() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, RefreshTokenCookie.cleared().toString())
                .build();
    }
}
