package com.servify.chat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.servify.IntegrationTest;
import com.servify.TestAccounts;
import com.servify.TestAccounts.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class ConversationControllerTests {

    @Autowired
    private MockMvc mockMvc;

    private Account client;
    private Account provider;
    private String slug;

    @BeforeEach
    void setUp() throws Exception {
        client = TestAccounts.register(mockMvc, "CLIENT");
        provider = TestAccounts.registerProviderWithProfile(mockMvc);
        slug = TestAccounts.slugOf(mockMvc, provider);
    }

    @Test
    void clienteIniciaEPrestadorResponde() throws Exception {
        String id = start(client, "Olá! Faz pintura de fachada?");

        mockMvc.perform(get("/api/conversations").header("Authorization", provider.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(id))
                .andExpect(jsonPath("$.content[0].other.name").value("Carlos S."))
                .andExpect(jsonPath("$.content[0].lastMessage").value("Olá! Faz pintura de fachada?"))
                .andExpect(jsonPath("$.content[0].lastMessageMine").value(false))
                .andExpect(jsonPath("$.content[0].unreadCount").value(1));

        send(provider, id, "Faço sim. Qual o tamanho da casa?").andExpect(status().isCreated())
                .andExpect(jsonPath("$.mine").value(true));

        mockMvc.perform(get("/api/conversations/" + id + "/messages").header("Authorization", client.bearer()))
                .andExpect(jsonPath("$.messages.length()").value(2))
                .andExpect(jsonPath("$.messages[0].mine").value(true))
                .andExpect(jsonPath("$.messages[1].body").value("Faço sim. Qual o tamanho da casa?"))
                .andExpect(jsonPath("$.hasMore").value(false));
        mockMvc.perform(get("/api/conversations/" + id).header("Authorization", client.bearer()))
                .andExpect(jsonPath("$.other.slug").value(slug));
    }

    @Test
    void contaAsNaoLidasEZeraAoLer() throws Exception {
        String id = start(client, "Oi");
        send(provider, id, "Oi, tudo bem?");
        send(provider, id, "Como posso ajudar?");

        unread(client).andExpect(jsonPath("$.count").value(2));
        mockMvc.perform(put("/api/conversations/" + id + "/read").header("Authorization", client.bearer()))
                .andExpect(status().isNoContent());
        unread(client).andExpect(jsonPath("$.count").value(0));
        unread(provider).andExpect(jsonPath("$.count").value(0));
    }

    @Test
    void umaConversaPorClienteEPrestador() throws Exception {
        String first = start(client, "Primeira mensagem");
        String second = start(client, "Segunda mensagem");

        assertThat(second).isEqualTo(first);
        mockMvc.perform(get("/api/conversations/with/" + slug).header("Authorization", client.bearer()))
                .andExpect(jsonPath("$.id").value(first));
    }

    @Test
    void semConversaComOPrestadorRecebe404() throws Exception {
        mockMvc.perform(get("/api/conversations/with/" + slug).header("Authorization", client.bearer()))
                .andExpect(status().isNotFound());
    }

    @Test
    void prestadorNaoIniciaConversa() throws Exception {
        Account other = TestAccounts.registerProviderWithProfile(mockMvc);

        startRequest(other, "Oi").andExpect(status().isForbidden());
    }

    @Test
    void quemNaoParticipaNaoVeAConversa() throws Exception {
        String id = start(client, "Mensagem privada");
        Account stranger = TestAccounts.register(mockMvc, "CLIENT");

        mockMvc.perform(get("/api/conversations/" + id).header("Authorization", stranger.bearer()))
                .andExpect(status().isNotFound());
        send(stranger, id, "Intruso").andExpect(status().isNotFound());
    }

    @Test
    void mensagemVaziaOuLongaDemaisRecebe400() throws Exception {
        String id = start(client, "Oi");

        send(client, id, "   ").andExpect(status().isBadRequest());
        send(client, id, "a".repeat(1001)).andExpect(status().isBadRequest());
    }

    @Test
    void naoEnviaParaContaExcluida() throws Exception {
        String id = start(client, "Oi");
        mockMvc.perform(delete("/api/me")
                        .header("Authorization", provider.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\": \"%s\"}".formatted(TestAccounts.PASSWORD)))
                .andExpect(status().isNoContent());

        send(client, id, "Ainda está aí?").andExpect(status().isConflict());
        mockMvc.perform(get("/api/conversations").header("Authorization", client.bearer()))
                .andExpect(jsonPath("$.content[0].other.name").value("Usuário removido"))
                .andExpect(jsonPath("$.content[0].other.removed").value(true));
    }

    @Test
    void carregaMensagensAnterioresEmPaginas() throws Exception {
        String id = start(client, "Mensagem 1");
        for (int i = 2; i <= 5; i++) {
            send(client, id, "Mensagem " + i);
        }

        String body = mockMvc.perform(get("/api/conversations/" + id + "/messages")
                        .header("Authorization", client.bearer())
                        .param("size", "2"))
                .andExpect(jsonPath("$.messages[0].body").value("Mensagem 4"))
                .andExpect(jsonPath("$.messages[1].body").value("Mensagem 5"))
                .andExpect(jsonPath("$.hasMore").value(true))
                .andReturn().getResponse().getContentAsString();
        String oldest = JsonPath.read(body, "$.messages[0].createdAt");

        mockMvc.perform(get("/api/conversations/" + id + "/messages")
                        .header("Authorization", client.bearer())
                        .param("size", "2")
                        .param("before", oldest))
                .andExpect(jsonPath("$.messages[0].body").value("Mensagem 2"))
                .andExpect(jsonPath("$.messages[1].body").value("Mensagem 3"));
    }

    @Test
    void semLoginRecebe401() throws Exception {
        mockMvc.perform(get("/api/conversations")).andExpect(status().isUnauthorized());
    }

    private String start(Account account, String message) throws Exception {
        String body = startRequest(account, message)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions startRequest(Account account, String message) throws Exception {
        return mockMvc.perform(post("/api/conversations")
                .header("Authorization", account.bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"providerSlug\": \"%s\", \"body\": \"%s\"}".formatted(slug, message)));
    }

    private ResultActions send(Account account, String id, String message) throws Exception {
        return mockMvc.perform(post("/api/conversations/" + id + "/messages")
                .header("Authorization", account.bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"body\": \"%s\"}".formatted(message)));
    }

    private ResultActions unread(Account account) throws Exception {
        return mockMvc.perform(get("/api/conversations/unread-count").header("Authorization", account.bearer()));
    }
}
