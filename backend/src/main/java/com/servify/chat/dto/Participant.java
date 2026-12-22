package com.servify.chat.dto;

/** Quem está do outro lado da conversa. O slug só vem quando é um prestador com perfil ativo. */
public record Participant(String name, String avatarUrl, String slug, boolean removed) {
}
