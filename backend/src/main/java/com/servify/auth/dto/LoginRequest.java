package com.servify.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Locale;

/**
 * No login não se valida o formato do e-mail nem a regra de senha:
 * qualquer dado errado recebe a mesma resposta genérica de credenciais inválidas.
 */
public record LoginRequest(

        @NotBlank(message = "Informe o e-mail.")
        @Size(max = 254, message = "E-mail ou senha inválidos.")
        String email,

        @NotBlank(message = "Informe a senha.")
        @Size(max = 72, message = "E-mail ou senha inválidos.")
        String password) {

    /** RN01: o e-mail é comparado sem diferenciar maiúsculas de minúsculas. */
    public LoginRequest {
        email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }
}
