package com.servify.provider;

import com.servify.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;

/** Ações que dependem do perfil profissional já salvo (US03). */
public class ProviderProfileRequiredException extends BusinessException {

    public ProviderProfileRequiredException(String message) {
        super(HttpStatus.CONFLICT, "Perfil profissional pendente", message);
    }
}
