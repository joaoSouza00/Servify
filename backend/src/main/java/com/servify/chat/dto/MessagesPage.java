package com.servify.chat.dto;

import java.util.List;

/** Mensagens da mais antiga para a mais nova; hasMore indica que há anteriores. */
public record MessagesPage(List<MessageResponse> messages, boolean hasMore) {
}
