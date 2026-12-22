package com.servify.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.servify.IntegrationTest;
import com.servify.TestAccounts;
import com.servify.TestAccounts.Account;
import com.servify.TestPosts;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class AccountDeletionTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void excluiAContaEEncerraASessao() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");

        deleteAccount(client, TestAccounts.PASSWORD)
                .andExpect(status().isNoContent())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=0")));

        login(client.email(), TestAccounts.PASSWORD).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/me").header("Authorization", client.bearer()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void dadosPessoaisSaoAnonimizados() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");

        deleteAccount(client, TestAccounts.PASSWORD).andExpect(status().isNoContent());

        Map<String, Object> row = jdbc.queryForMap(
                "select name, email, deleted_at from users where email like 'removido-%' order by deleted_at desc limit 1");
        assertThat(row.get("name")).isEqualTo("Usuário removido");
        assertThat((String) row.get("email")).endsWith("@servify.invalid");
        assertThat(jdbc.queryForObject("select count(*) from users where email = ?", Integer.class, client.email()))
                .isZero();
    }

    @Test
    void oMesmoEmailPodeCriarContaNovaDepois() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        deleteAccount(client, TestAccounts.PASSWORD);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Nova Conta", "email": "%s", "password": "%s", "role": "CLIENT"}
                                """.formatted(client.email(), TestAccounts.PASSWORD)))
                .andExpect(status().isCreated());
    }

    @Test
    void prestadorSomeDoPerfilDoFeedEDasPublicacoes() throws Exception {
        Account provider = TestAccounts.registerCompleteProvider(mockMvc);
        String slug = TestAccounts.slugOf(mockMvc, provider);
        String postId = TestPosts.create(mockMvc, provider);

        deleteAccount(provider, TestAccounts.PASSWORD).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/providers/" + slug)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/posts/" + postId)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/feed").param("size", "50"))
                .andExpect(jsonPath("$.content[*].id", not(hasItem(postId))));
        Map<String, Object> profile = jdbc.queryForMap(
                "select whatsapp, avatar_url, completed from provider_profiles where slug like 'removido-%' "
                        + "and user_id = (select provider_id from posts where id = ?)",
                UUID.fromString(postId));
        assertThat(profile.get("whatsapp")).isNull();
        assertThat(profile.get("avatar_url")).isNull();
        assertThat(profile.get("completed")).isEqualTo(false);
    }

    @Test
    void avaliacoesDoClienteFicamComoUsuarioRemovido() throws Exception {
        String slug = TestAccounts.slugOf(mockMvc, TestAccounts.registerProviderWithProfile(mockMvc));
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        mockMvc.perform(post("/api/providers/" + slug + "/reviews")
                        .header("Authorization", client.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\": 5, \"comment\": \"Muito bom\"}"))
                .andExpect(status().isCreated());

        deleteAccount(client, TestAccounts.PASSWORD);

        mockMvc.perform(get("/api/providers/" + slug + "/reviews"))
                .andExpect(jsonPath("$.content[0].authorName").value("Usuário removido"))
                .andExpect(jsonPath("$.content[0].comment").value("Muito bom"));
        mockMvc.perform(get("/api/providers/" + slug)).andExpect(jsonPath("$.ratingCount").value(1));
    }

    @Test
    void senhaErradaNaoExclui() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");

        deleteAccount(client, "senhaErrada9")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("password"));
        login(client.email(), TestAccounts.PASSWORD).andExpect(status().isOk());
    }

    @Test
    void semLoginRecebe401() throws Exception {
        mockMvc.perform(delete("/api/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\": \"qualquer1\"}"))
                .andExpect(status().isUnauthorized());
    }

    private ResultActions deleteAccount(Account account, String password) throws Exception {
        return mockMvc.perform(delete("/api/me")
                .header("Authorization", account.bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\": \"%s\"}".formatted(password)));
    }

    private ResultActions login(String email, String password) throws Exception {
        return mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\": \"%s\", \"password\": \"%s\"}".formatted(email, password)));
    }
}
