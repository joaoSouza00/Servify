package com.servify.post.dto;

import java.util.UUID;

/** Item da grade do portfólio: só a capa (primeira imagem, RN08). */
public record PostSummary(UUID id, String description, String coverUrl) {
}
