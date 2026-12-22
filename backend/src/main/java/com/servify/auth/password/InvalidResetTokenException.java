package com.servify.auth.password;

import com.servify.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;

public class InvalidResetTokenException extends BusinessException {

    public InvalidResetTokenException() {
        super(HttpStatus.BAD_REQUEST, "Link inválido",
                "Este link de redefinição é inválido ou expirou. Peça um novo.");
    }
}
