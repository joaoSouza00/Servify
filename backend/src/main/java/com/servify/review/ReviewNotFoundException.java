package com.servify.review;

import com.servify.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;

public class ReviewNotFoundException extends BusinessException {

    public ReviewNotFoundException() {
        super(HttpStatus.NOT_FOUND, "Não encontrada", "Avaliação não encontrada.");
    }
}
