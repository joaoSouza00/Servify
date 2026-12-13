package com.servify.auth;

import com.servify.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;

/**
 * Login recusado. A mensagem é a mesma para e-mail inexistente e senha errada,
 * para não revelar quais e-mails têm conta (US02).
 */
public class InvalidCredentialsException extends BusinessException {

    public InvalidCredentialsException() {
        super(HttpStatus.UNAUTHORIZED, "Não autorizado", "E-mail ou senha inválidos.");
    }
}
