package com.servify.chat.dto;

import java.util.UUID;

public record ConversationResponse(UUID id, Participant other) {
}
