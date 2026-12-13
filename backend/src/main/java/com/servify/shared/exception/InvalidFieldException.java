package com.servify.shared.exception;

import org.springframework.http.HttpStatus;

/** Erro de validação de um campo que só o serviço consegue verificar (ex.: senha atual incorreta). */
public class InvalidFieldException extends BusinessException {

    private final String field;

    public InvalidFieldException(String field, String message) {
        super(HttpStatus.BAD_REQUEST, "Dados inválidos", message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
