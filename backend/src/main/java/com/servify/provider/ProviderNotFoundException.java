package com.servify.provider;

import com.servify.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;

public class ProviderNotFoundException extends BusinessException {

    public ProviderNotFoundException() {
        super(HttpStatus.NOT_FOUND, "Não encontrado", "Perfil não encontrado.");
    }
}
