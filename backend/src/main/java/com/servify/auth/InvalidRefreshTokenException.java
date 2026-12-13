package com.servify.auth;

import com.servify.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;

/** Refresh token ausente, desconhecido, expirado ou revogado: o usuário precisa entrar de novo. */
public class InvalidRefreshTokenException extends BusinessException {

    public InvalidRefreshTokenException() {
        super(HttpStatus.UNAUTHORIZED, "Sessão expirada", "Sua sessão expirou. Entre novamente.");
    }
}
