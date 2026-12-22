package com.servify.chat;

import com.servify.chat.ConversationRepository.UnreadRow;
import com.servify.chat.dto.ConversationResponse;
import com.servify.chat.dto.ConversationSummary;
import com.servify.chat.dto.MessageResponse;
import com.servify.chat.dto.MessagesPage;
import com.servify.chat.dto.Participant;
import com.servify.provider.ProviderNotFoundException;
import com.servify.provider.ProviderProfile;
import com.servify.provider.ProviderProfileRepository;
import com.servify.review.AuthorName;
import com.servify.shared.web.PageRequests;
import com.servify.shared.web.PageResponse;
import com.servify.user.User;
import com.servify.user.UserRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

/** US16 — Mensagens entre cliente e prestador. */
@Service
public class ConversationService {

    static final int MAX_PAGE_SIZE = 50;

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ProviderProfileRepository profileRepository;
    private final TransactionTemplate transaction;
    private final Clock clock;

    public ConversationService(
            ConversationRepository conversationRepository,
            MessageRepository messageRepository,
            UserRepository userRepository,
            ProviderProfileRepository profileRepository,
            PlatformTransactionManager transactionManager,
            Clock clock) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.transaction = new TransactionTemplate(transactionManager);
        this.clock = clock;
    }

    /**
     * RN24: só o cliente inicia a conversa, e existe uma por par cliente-prestador.
     * Se ela já existe, a mensagem entra na mesma conversa.
     */
    public UUID start(UUID clientId, String providerSlug, String body) {
        ProviderProfile profile = profileRepository.findPublicBySlug(providerSlug)
                .orElseThrow(ProviderNotFoundException::new);
        try {
            return transaction.execute(status -> sendFirst(clientId, profile.getUserId(), body));
        } catch (DataIntegrityViolationException e) {
            // Duas mensagens simultâneas criaram a mesma conversa: a segunda entra na que ficou.
            return transaction.execute(status -> sendFirst(clientId, profile.getUserId(), body));
        }
    }

    @Transactional(readOnly = true)
    public Optional<UUID> findWith(UUID clientId, String providerSlug) {
        return profileRepository.findPublicBySlug(providerSlug)
                .flatMap(profile -> conversationRepository.findByClientIdAndProviderId(clientId, profile.getUserId()))
                .map(Conversation::getId);
    }

    @Transactional(readOnly = true)
    public PageResponse<ConversationSummary> list(UUID userId, int page, int size) {
        Page<Conversation> conversations = conversationRepository.findForUser(
                userId, PageRequests.of(page, size, MAX_PAGE_SIZE));
        Map<UUID, Long> unread = unreadByConversation(userId);
        return PageResponse.from(conversations.map(c -> new ConversationSummary(
                c.getId(),
                participant(c.otherParticipant(userId)),
                c.getLastMessagePreview(),
                c.getLastSenderId().equals(userId),
                c.getLastMessageAt(),
                unread.getOrDefault(c.getId(), 0L))));
    }

    @Transactional(readOnly = true)
    public ConversationResponse get(UUID userId, UUID conversationId) {
        Conversation conversation = findOwned(userId, conversationId);
        return new ConversationResponse(conversation.getId(), participant(conversation.otherParticipant(userId)));
    }

    @Transactional(readOnly = true)
    public MessagesPage messages(UUID userId, UUID conversationId, Instant before, int size) {
        findOwned(userId, conversationId);
        int limit = Math.clamp(size, 1, MAX_PAGE_SIZE);
        Instant upTo = before == null ? clock.instant().plusSeconds(60) : before;
        List<Message> found = messageRepository.findBefore(conversationId, upTo, PageRequest.of(0, limit + 1));
        boolean hasMore = found.size() > limit;
        List<MessageResponse> messages = found.stream()
                .limit(limit)
                .map(m -> toResponse(m, userId))
                .toList()
                .reversed();
        return new MessagesPage(messages, hasMore);
    }

    @Transactional
    public MessageResponse send(UUID userId, UUID conversationId, String body) {
        Conversation conversation = findOwned(userId, conversationId);
        if (conversation.otherParticipant(userId).getDeletedAt() != null) {
            throw new RecipientRemovedException();
        }
        User sender = conversation.isClient(userId) ? conversation.getClient() : conversation.getProvider();
        return toResponse(append(conversation, sender, body), userId);
    }

    @Transactional
    public void markRead(UUID userId, UUID conversationId) {
        findOwned(userId, conversationId).markRead(userId, clock.instant());
    }

    @Transactional(readOnly = true)
    public long unreadCount(UUID userId) {
        return conversationRepository.countUnread(userId).stream().mapToLong(UnreadRow::getUnread).sum();
    }

    private UUID sendFirst(UUID clientId, UUID providerId, String body) {
        User client = userRepository.findByIdAndDeletedAtIsNull(clientId)
                .orElseThrow(ConversationNotFoundException::new);
        Conversation conversation = conversationRepository.findByClientIdAndProviderId(clientId, providerId)
                .orElseGet(() -> new Conversation(client, userRepository.getReferenceById(providerId)));
        append(conversation, client, body);
        conversationRepository.flush();
        return conversation.getId();
    }

    private Message append(Conversation conversation, User sender, String body) {
        Message message = new Message(conversation, sender, body, clock.instant());
        conversation.registerMessage(message);
        conversationRepository.save(conversation);
        return messageRepository.save(message);
    }

    private Conversation findOwned(UUID userId, UUID conversationId) {
        return conversationRepository.findWithParticipantsById(conversationId)
                .filter(c -> c.hasParticipant(userId))
                .orElseThrow(ConversationNotFoundException::new);
    }

    private Map<UUID, Long> unreadByConversation(UUID userId) {
        return conversationRepository.countUnread(userId).stream()
                .collect(Collectors.toMap(UnreadRow::getConversationId, UnreadRow::getUnread));
    }

    /** O prestador aparece pelo nome profissional; o cliente, como nas avaliações ("Mariana C."). */
    private Participant participant(User user) {
        boolean removed = user.getDeletedAt() != null;
        if (removed) {
            return new Participant(AuthorName.REMOVED, null, null, true);
        }
        return profileRepository.findById(user.getId())
                .map(p -> new Participant(p.getProfessionalName(), p.getAvatarUrl(), p.getSlug(), false))
                .orElseGet(() -> new Participant(AuthorName.of(user.getName(), false), null, null, false));
    }

    private static MessageResponse toResponse(Message message, UUID userId) {
        return new MessageResponse(
                message.getId(), message.getBody(), message.getSender().getId().equals(userId), message.getCreatedAt());
    }
}
