package com.servify.chat;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface ConversationRepository extends JpaRepository<Conversation, UUID> {

    @EntityGraph(attributePaths = {"client", "provider"})
    Optional<Conversation> findWithParticipantsById(UUID id);

    Optional<Conversation> findByClientIdAndProviderId(UUID clientId, UUID providerId);

    @EntityGraph(attributePaths = {"client", "provider"})
    @Query(value = "select c from Conversation c where c.client.id = :userId or c.provider.id = :userId "
            + "order by c.lastMessageAt desc",
            countQuery = "select count(c) from Conversation c where c.client.id = :userId or c.provider.id = :userId")
    Page<Conversation> findForUser(UUID userId, Pageable pageable);

    /** RN26: mensagens do outro lado que chegaram depois da última leitura. */
    @Query(nativeQuery = true, value = """
            SELECT m.conversation_id AS "conversationId", count(*) AS "unread"
            FROM messages m
            JOIN conversations c ON c.id = m.conversation_id
            WHERE (c.client_id = :userId OR c.provider_id = :userId)
              AND m.sender_id <> :userId
              AND m.created_at > COALESCE(
                    CASE WHEN c.client_id = :userId THEN c.client_last_read_at ELSE c.provider_last_read_at END,
                    '-infinity'::timestamptz)
            GROUP BY m.conversation_id
            """)
    List<UnreadRow> countUnread(UUID userId);

    interface UnreadRow {

        UUID getConversationId();

        long getUnread();
    }
}
