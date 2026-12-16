package com.servify.post.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Campos de texto da publicação, na criação e na edição. As imagens vêm em partes separadas do multipart. */
public record CreatePostRequest(

        @NotBlank(message = "Informe a descrição.")
        @Size(min = 10, max = 1000, message = "A descrição deve ter entre 10 e 1.000 caracteres.")
        String description,

        @NotNull(message = "Escolha uma categoria.")
        Short categoryId,

        @PositiveOrZero(message = "O preço não pode ser negativo.")
        @Digits(integer = 8, fraction = 2, message = "Preço inválido.")
        BigDecimal priceMin,

        @PositiveOrZero(message = "O preço não pode ser negativo.")
        @Digits(integer = 8, fraction = 2, message = "Preço inválido.")
        BigDecimal priceMax) {

    public CreatePostRequest {
        description = description == null ? null : description.strip();
    }
}
