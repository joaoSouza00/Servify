package com.servify.auth;

import com.servify.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;

/** RN01: o e-mail é único, sem diferenciar maiúsculas de minúsculas. */
public class EmailAlreadyRegisteredException extends BusinessException {

    public EmailAlreadyRegisteredException() {
        super(HttpStatus.CONFLICT, "Conflito", "E-mail já cadastrado.");
    }
}
