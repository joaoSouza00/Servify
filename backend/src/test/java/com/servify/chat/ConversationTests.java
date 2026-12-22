package com.servify.chat;

import static org.assertj.core.api.Assertions.assertThat;

import com.servify.user.Role;
import com.servify.user.User;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class ConversationTests {

    private final User client = user(Role.CLIENT);
    private final User provider = user(Role.PROVIDER);
    private final Conversation conversation = new Conversation(client, provider);

    @Test
    void previaCortaMensagensLongas() {
        conversation.registerMessage(new Message(conversation, client, "a".repeat(300), Instant.now()));

        assertThat(conversation.getLastMessagePreview()).hasSize(Conversation.PREVIEW_LENGTH).endsWith("…");
    }

    @Test
    void quemEnviaJaLeuASuaMensagem() {
        Instant sentAt = Instant.parse("2026-12-21T12:00:00Z");

        conversation.registerMessage(new Message(conversation, provider, "Oi", sentAt));

        assertThat(conversation.getProviderLastReadAt()).isEqualTo(sentAt);
        assertThat(conversation.getClientLastReadAt()).isNull();
        assertThat(conversation.getLastSenderId()).isEqualTo(provider.getId());
    }

    @Test
    void sabeQuemEstaDoOutroLado() {
        assertThat(conversation.otherParticipant(client.getId())).isSameAs(provider);
        assertThat(conversation.otherParticipant(provider.getId())).isSameAs(client);
        assertThat(conversation.hasParticipant(UUID.randomUUID())).isFalse();
    }

    private static User user(Role role) {
        User user = new User("Ana Lima", UUID.randomUUID() + "@teste.com", "hash", role);
        ReflectionTestUtils.setField(user, "id", UUID.randomUUID());
        return user;
    }
}
