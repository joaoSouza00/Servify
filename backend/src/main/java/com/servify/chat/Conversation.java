package com.servify.chat;

import com.servify.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "conversations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Conversation {

    static final int PREVIEW_LENGTH = 200;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false, updatable = false)
    private User client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "provider_id", nullable = false, updatable = false)
    private User provider;

    @Column(name = "last_message_at", nullable = false)
    private Instant lastMessageAt;

    @Column(name = "last_message_preview", nullable = false, length = PREVIEW_LENGTH)
    private String lastMessagePreview;

    @Column(name = "last_sender_id", nullable = false)
    private UUID lastSenderId;

    @Column(name = "client_last_read_at")
    private Instant clientLastReadAt;

    @Column(name = "provider_last_read_at")
    private Instant providerLastReadAt;

    Conversation(User client, User provider) {
        this.client = client;
        this.provider = provider;
    }

    boolean isClient(UUID userId) {
        return client.getId().equals(userId);
    }

    boolean hasParticipant(UUID userId) {
        return isClient(userId) || provider.getId().equals(userId);
    }

    User otherParticipant(UUID userId) {
        return isClient(userId) ? provider : client;
    }

    void registerMessage(Message message) {
        String body = message.getBody();
        lastMessageAt = message.getCreatedAt();
        lastMessagePreview = body.length() <= PREVIEW_LENGTH ? body : body.substring(0, PREVIEW_LENGTH - 1) + "…";
        lastSenderId = message.getSender().getId();
        markRead(lastSenderId, lastMessageAt);
    }

    void markRead(UUID userId, Instant when) {
        if (isClient(userId)) {
            clientLastReadAt = when;
        } else {
            providerLastReadAt = when;
        }
    }
}
