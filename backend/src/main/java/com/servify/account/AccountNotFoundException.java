package com.servify.account;

import com.servify.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;

/** O token é válido, mas a conta não existe mais (ex.: foi excluída). */
public class AccountNotFoundException extends BusinessException {

    public AccountNotFoundException() {
        super(HttpStatus.UNAUTHORIZED, "Sessão expirada", "Sua sessão expirou. Entre novamente.");
    }
}
