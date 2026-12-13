package com.servify.auth;

import com.servify.auth.dto.AuthResponse;
import com.servify.auth.dto.LoginRequest;
import com.servify.auth.dto.RegisterRequest;
import com.servify.auth.dto.UserResponse;
import com.servify.auth.token.IssuedTokens;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** US01 — Cadastro. Responde 201 com o access token e grava o refresh token em cookie. */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return withSession(ResponseEntity.status(HttpStatus.CREATED), authService.register(request));
    }

    /** US02 — Login (RF02). */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return withSession(ResponseEntity.ok(), authService.login(request));
    }

    /** US02 — Renova a sessão a partir do cookie do refresh token (RF03). */
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = RefreshTokenCookie.NAME, required = false) String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidRefreshTokenException();
        }
        return withSession(ResponseEntity.ok(), authService.refresh(refreshToken));
    }

    /** US02 — Logout (RF04). Sempre 204: sair de uma sessão que já não existe não é erro. */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = RefreshTokenCookie.NAME, required = false) String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            authService.logout(refreshToken);
        }
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, RefreshTokenCookie.cleared().toString())
                .build();
    }

    private static ResponseEntity<AuthResponse> withSession(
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
}
