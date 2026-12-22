package com.servify.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StartConversationRequest(

        @NotBlank(message = "Informe o prestador.")
        String providerSlug,

        @NotBlank(message = "Escreva uma mensagem.")
        @Size(max = 1000, message = "A mensagem deve ter no máximo 1.000 caracteres.")
        String body) {

    public StartConversationRequest {
        body = body == null ? null : body.strip();
    }
}
