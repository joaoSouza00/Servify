package com.servify.auth.password.dto;

import com.servify.shared.validation.StrongPassword;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(

        @NotBlank(message = "Link inválido.")
        @Size(max = 100, message = "Link inválido.")
        String token,

        @StrongPassword
        String newPassword) {
}
