package com.servify.chat;

import com.servify.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;

public class RecipientRemovedException extends BusinessException {

    public RecipientRemovedException() {
        super(HttpStatus.CONFLICT, "Conta excluída", "Esta pessoa excluiu a conta e não recebe mais mensagens.");
    }
}
