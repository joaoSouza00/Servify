package com.servify.shared.exception;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

/**
 * Violação de regra de negócio. A mensagem é mostrada ao usuário,
 * por isso deve estar em português e sem detalhes técnicos (RNF11).
 */
public abstract class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final String title;

    protected BusinessException(HttpStatus status, String title, String message) {
        super(message);
        this.status = status;
        this.title = title;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getTitle() {
        return title;
    }

    /** Cabeçalhos extras da resposta (ex.: Retry-After). Por padrão, nenhum. */
    public HttpHeaders getHeaders() {
        return new HttpHeaders();
    }
}
