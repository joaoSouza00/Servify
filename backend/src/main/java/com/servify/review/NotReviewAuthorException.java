package com.servify.review;

import com.servify.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;

/** RN18 */
public class NotReviewAuthorException extends BusinessException {

    public NotReviewAuthorException() {
        super(HttpStatus.FORBIDDEN, "Acesso negado", "Você só pode alterar as suas avaliações.");
    }
}
