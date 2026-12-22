package com.servify.auth.token;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Hash SHA-256 dos tokens opacos. O banco guarda só o hash (ADR-002):
 * se ele vazar, os tokens não podem ser reutilizados.
 */
public final class TokenHasher {

    private TokenHasher() {
    }

    /** Retorna o SHA-256 em hexadecimal (64 caracteres). */
    public static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            // Toda JVM é obrigada a ter SHA-256; se faltar, é erro de ambiente.
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }
}
