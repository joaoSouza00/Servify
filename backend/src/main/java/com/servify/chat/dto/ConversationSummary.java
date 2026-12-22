package com.servify.chat.dto;

import java.time.Instant;
import java.util.UUID;

public record ConversationSummary(
        UUID id,
        Participant other,
        String lastMessage,
        boolean lastMessageMine,
        Instant lastMessageAt,
        long unreadCount) {
}
