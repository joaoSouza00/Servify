package com.servify.chat.dto;

import java.time.Instant;
import java.util.UUID;

public record MessageResponse(UUID id, String body, boolean mine, Instant createdAt) {
}
