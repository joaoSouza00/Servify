package com.servify.post;

import com.servify.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;

public class PostNotFoundException extends BusinessException {

    public PostNotFoundException() {
        super(HttpStatus.NOT_FOUND, "Não encontrada", "Publicação não encontrada.");
    }
}
