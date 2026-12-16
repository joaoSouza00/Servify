package com.servify.post;

import com.servify.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;

/** RN11 */
public class NotPostOwnerException extends BusinessException {

    public NotPostOwnerException() {
        super(HttpStatus.FORBIDDEN, "Acesso negado", "Você só pode alterar as suas publicações.");
    }
}
