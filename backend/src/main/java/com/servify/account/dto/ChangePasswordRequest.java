package com.servify.account.dto;

import com.servify.shared.validation.StrongPassword;
import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequest(

        @NotBlank(message = "Informe a senha atual.")
        String currentPassword,

        @StrongPassword
        String newPassword) {
}
