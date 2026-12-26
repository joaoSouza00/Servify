package com.servify.like;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.servify.IntegrationTest;
import com.servify.TestAccounts;
import com.servify.TestAccounts.Account;
import com.servify.TestPosts;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
class PostLikeControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private Account provider;
    private String url;
    private String postId;

    @BeforeEach
    void createPost() throws Exception {
        provider = TestAccounts.registerCompleteProvider(mockMvc);
        postId = TestPosts.create(mockMvc, provider);
        url = "/api/posts/" + postId + "/like";
    }

    @Test
    void curtirDuasVezesContaUmaSo() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");

        for (int i = 0; i < 2; i++) {
            mockMvc.perform(put(url).header("Authorization", client.bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.count").value(1))
                    .andExpect(jsonPath("$.likedByMe").value(true));
        }
    }

    @Test
    void descurtirRemoveSoAMinhaCurtida() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        mockMvc.perform(put(url).header("Authorization", client.bearer()));
        mockMvc.perform(put(url).header("Authorization", provider.bearer()));

        mockMvc.perform(delete(url).header("Authorization", client.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.likedByMe").value(false));
    }

    @Test
    void visitanteVeOTotalMasNaoCurte() throws Exception {
        mockMvc.perform(put(url).header("Authorization", TestAccounts.register(mockMvc, "CLIENT").bearer()));

        mockMvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.likedByMe").value(false));
        mockMvc.perform(put(url)).andExpect(status().isUnauthorized());
        mockMvc.perform(delete(url)).andExpect(status().isUnauthorized());
    }

    @Test
    void feedMostraOTotalESeEuCurti() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        mockMvc.perform(put(url).header("Authorization", client.bearer()));

        mockMvc.perform(get("/api/feed").header("Authorization", client.bearer()))
                .andExpect(jsonPath("$.content[0].id").value(postId))
                .andExpect(jsonPath("$.content[0].likeCount").value(1))
                .andExpect(jsonPath("$.content[0].likedByMe").value(true));
        mockMvc.perform(get("/api/feed"))
                .andExpect(jsonPath("$.content[0].likeCount").value(1))
                .andExpect(jsonPath("$.content[0].likedByMe").value(false));
    }

    @Test
    void publicacaoInexistenteOuExcluidaRetorna404() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        jdbc.update("update posts set deleted_at = now() where id = ?", UUID.fromString(postId));

        mockMvc.perform(put(url).header("Authorization", client.bearer())).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/posts/" + UUID.randomUUID() + "/like")).andExpect(status().isNotFound());
    }

    @Test
    void excluirAContaRemoveAsCurtidas() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        mockMvc.perform(put(url).header("Authorization", client.bearer()));

        mockMvc.perform(delete("/api/me")
                        .header("Authorization", client.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\": \"%s\"}".formatted(TestAccounts.PASSWORD)))
                .andExpect(status().isNoContent());

        assertThat(jdbc.queryForObject("select count(*) from post_likes where post_id = ?", Integer.class,
                UUID.fromString(postId))).isZero();
    }
}
