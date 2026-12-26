package com.servify.shared.web;

import java.util.UUID;
import org.springframework.security.oauth2.jwt.Jwt;

public final class Viewer {

    private Viewer() {
    }

    /** Usuário logado, ou nulo nas rotas públicas acessadas por visitantes. */
    public static UUID idOf(Jwt jwt) {
        return jwt == null ? null : UUID.fromString(jwt.getSubject());
    }
}
