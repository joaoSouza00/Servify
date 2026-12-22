package com.servify.chat;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface MessageRepository extends JpaRepository<Message, UUID> {

    @Query("select m from Message m where m.conversation.id = :conversationId and m.createdAt < :before "
            + "order by m.createdAt desc, m.id desc")
    List<Message> findBefore(UUID conversationId, Instant before, Pageable pageable);
}
