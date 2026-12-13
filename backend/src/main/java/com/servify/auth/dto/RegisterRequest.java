package com.servify.auth.dto;

import com.servify.shared.validation.StrongPassword;
import com.servify.user.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Locale;

public record RegisterRequest(

        @NotBlank(message = "Informe o nome.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String name,

        @NotBlank(message = "Informe o e-mail.")
        @Email(message = "E-mail inválido.")
        @Size(max = 254, message = "O e-mail deve ter no máximo 254 caracteres.")
        String email,

        @StrongPassword
        String password,

        @NotNull(message = "Informe o tipo de conta (CLIENT ou PROVIDER).")
        Role role) {

    /**
     * Normaliza antes da validação: tira espaços das pontas e
     * deixa o e-mail em minúsculo (RN01). A senha não é alterada.
     */
    public RegisterRequest {
        name = name == null ? null : name.strip();
        email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }
}
