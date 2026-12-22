package com.servify.chat;

import com.servify.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;

/** Também usada quando a conversa existe mas não é de quem pediu, para não revelar que ela existe. */
public class ConversationNotFoundException extends BusinessException {

    public ConversationNotFoundException() {
        super(HttpStatus.NOT_FOUND, "Não encontrada", "Conversa não encontrada.");
    }
}
