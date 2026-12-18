package com.servify.review.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** RN15 */
public record ReviewRequest(

        @NotNull(message = "Escolha uma nota de 1 a 5.")
        @Min(value = 1, message = "A nota deve ser de 1 a 5.")
        @Max(value = 5, message = "A nota deve ser de 1 a 5.")
        Integer rating,

        @Size(max = 500, message = "O comentário deve ter no máximo 500 caracteres.")
        String comment) {

    public ReviewRequest {
        comment = comment == null || comment.isBlank() ? null : comment.strip();
    }
}
