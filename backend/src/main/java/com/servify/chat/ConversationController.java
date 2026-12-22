package com.servify.chat;

import com.servify.chat.dto.ConversationResponse;
import com.servify.chat.dto.ConversationSummary;
import com.servify.chat.dto.MessageResponse;
import com.servify.chat.dto.MessagesPage;
import com.servify.chat.dto.SendMessageRequest;
import com.servify.chat.dto.StartConversationRequest;
import com.servify.chat.dto.UnreadCount;
import com.servify.shared.web.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** US16 — Mensagens. */
@Tag(name = "Mensagens")
@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    /** Cliente manda a primeira mensagem para um prestador (ou continua a conversa que já existe). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, UUID> start(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody StartConversationRequest request) {
        return Map.of("id", conversationService.start(userId(jwt), request.providerSlug(), request.body()));
    }

    @GetMapping
    public PageResponse<ConversationSummary> list(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return conversationService.list(userId(jwt), page, size);
    }

    /** Conversa do cliente com o prestador do perfil, se já existir. */
    @GetMapping("/with/{slug}")
    public ResponseEntity<Map<String, UUID>> findWith(@AuthenticationPrincipal Jwt jwt, @PathVariable String slug) {
        return conversationService.findWith(userId(jwt), slug)
                .map(id -> ResponseEntity.ok(Map.of("id", id)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/unread-count")
    public UnreadCount unreadCount(@AuthenticationPrincipal Jwt jwt) {
        return new UnreadCount(conversationService.unreadCount(userId(jwt)));
    }

    @GetMapping("/{id}")
    public ConversationResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return conversationService.get(userId(jwt), id);
    }

    @GetMapping("/{id}/messages")
    public MessagesPage messages(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant before,
            @RequestParam(defaultValue = "30") int size) {
        return conversationService.messages(userId(jwt), id, before, size);
    }

    @PostMapping("/{id}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse send(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody SendMessageRequest request) {
        return conversationService.send(userId(jwt), id, request.body());
    }

    @PutMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        conversationService.markRead(userId(jwt), id);
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
