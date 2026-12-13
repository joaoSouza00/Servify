package com.servify.provider.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProviderProfileRequest(

        @NotBlank(message = "Informe o nome profissional.")
        @Size(max = 100, message = "O nome profissional deve ter no máximo 100 caracteres.")
        String professionalName,

        @NotNull(message = "Escolha uma categoria.")
        Short categoryId,

        @NotBlank(message = "Informe a cidade.")
        @Size(max = 100, message = "A cidade deve ter no máximo 100 caracteres.")
        String city,

        @Size(max = 100, message = "O bairro deve ter no máximo 100 caracteres.")
        String neighborhood,

        @NotBlank(message = "Informe o WhatsApp.")
        String whatsapp,

        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres.")
        String bio) {

    public ProviderProfileRequest {
        professionalName = strip(professionalName);
        city = strip(city);
        neighborhood = blankToNull(neighborhood);
        bio = blankToNull(bio);
    }

    private static String strip(String value) {
        return value == null ? null : value.strip();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
