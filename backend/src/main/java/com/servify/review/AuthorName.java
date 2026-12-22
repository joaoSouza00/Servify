package com.servify.review;

/**
 * Nome do autor como aparece nas avaliações: primeiro nome e inicial do último
 * sobrenome ("Diego Martins Souza" vira "Diego S."). Conta excluída vira "Usuário removido" (RN22).
 */
public final class AuthorName {

    public static final String REMOVED = "Usuário removido";

    private AuthorName() {
    }

    public static String of(String fullName, boolean removed) {
        if (removed || fullName == null || fullName.isBlank()) {
            return REMOVED;
        }
        String[] parts = fullName.strip().split("\\s+");
        String first = parts[0];
        if (parts.length == 1) {
            return first;
        }
        String last = parts[parts.length - 1];
        return first + " " + Character.toUpperCase(last.charAt(0)) + ".";
    }
}
