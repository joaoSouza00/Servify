package com.servify.review;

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
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class ManageReviewControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void clienteVeSuaPropriaAvaliacao() throws Exception {
        String slug = providerSlug();
        Account client = TestAccounts.register(mockMvc, "CLIENT");

        mine(client, slug).andExpect(status().isNotFound());
        String id = create(client, slug, 4);
        mine(client, slug)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.rating").value(4));
    }

    @Test
    void minhaAvaliacaoExigeLogin() throws Exception {
        mockMvc.perform(get("/api/providers/" + providerSlug() + "/reviews/mine"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void editaNotaEComentarioERecalculaAMedia() throws Exception {
        String slug = providerSlug();
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        String id = create(client, slug, 2);
        create(TestAccounts.register(mockMvc, "CLIENT"), slug, 4);

        edit(client, id, "{\"rating\": 5, \"comment\": \"Voltou e resolveu tudo.\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.comment").value("Voltou e resolveu tudo."));

        mockMvc.perform(get("/api/providers/" + slug))
                .andExpect(jsonPath("$.ratingAvg").value(4.5))
                .andExpect(jsonPath("$.ratingCount").value(2));
    }

    @Test
    void edicaoValidaANota() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        String id = create(client, providerSlug(), 3);

        edit(client, id, "{\"rating\": 7}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("rating"));
    }

    @Test
    void excluiERecalculaAMedia() throws Exception {
        String slug = providerSlug();
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        String id = create(client, slug, 1);
        create(TestAccounts.register(mockMvc, "CLIENT"), slug, 5);

        mockMvc.perform(delete("/api/reviews/" + id).header("Authorization", client.bearer()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/providers/" + slug))
                .andExpect(jsonPath("$.ratingAvg").value(5.0))
                .andExpect(jsonPath("$.ratingCount").value(1));
        mine(client, slug).andExpect(status().isNotFound());
    }

    @Test
    void semAvaliacoesAMediaVoltaAZero() throws Exception {
        String slug = providerSlug();
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        String id = create(client, slug, 4);

        mockMvc.perform(delete("/api/reviews/" + id).header("Authorization", client.bearer()));

        mockMvc.perform(get("/api/providers/" + slug))
                .andExpect(jsonPath("$.ratingAvg").value(0.0))
                .andExpect(jsonPath("$.ratingCount").value(0));
    }

    @Test
    void depoisDeExcluirPodeAvaliarDeNovo() throws Exception {
        String slug = providerSlug();
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        String id = create(client, slug, 2);
        mockMvc.perform(delete("/api/reviews/" + id).header("Authorization", client.bearer()));

        create(client, slug, 5);
    }

    @Test
    void outroClienteNaoEditaNemExclui() throws Exception {
        String id = create(TestAccounts.register(mockMvc, "CLIENT"), providerSlug(), 5);
        Account other = TestAccounts.register(mockMvc, "CLIENT");

        edit(other, id, "{\"rating\": 1}").andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/reviews/" + id).header("Authorization", other.bearer()))
                .andExpect(status().isForbidden());
    }

    @Test
    void prestadorNaoMexeEmAvaliacoes() throws Exception {
        String id = create(TestAccounts.register(mockMvc, "CLIENT"), providerSlug(), 1);
        Account provider = TestAccounts.register(mockMvc, "PROVIDER");

        mockMvc.perform(delete("/api/reviews/" + id).header("Authorization", provider.bearer()))
                .andExpect(status().isForbidden());
    }

    @Test
    void avaliacaoInexistenteRecebe404() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");

        edit(client, UUID.randomUUID().toString(), "{\"rating\": 3}").andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/reviews/" + UUID.randomUUID()).header("Authorization", client.bearer()))
                .andExpect(status().isNotFound());
    }

    private String providerSlug() throws Exception {
        return TestAccounts.slugOf(mockMvc, TestAccounts.registerProviderWithProfile(mockMvc));
    }

    private String create(Account client, String slug, int rating) throws Exception {
        String body = mockMvc.perform(post("/api/providers/" + slug + "/reviews")
                        .header("Authorization", client.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\": %d}".formatted(rating)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions mine(Account client, String slug) throws Exception {
        return mockMvc.perform(get("/api/providers/" + slug + "/reviews/mine")
                .header("Authorization", client.bearer()));
    }

    private ResultActions edit(Account client, String id, String body) throws Exception {
        return mockMvc.perform(put("/api/reviews/" + id)
                .header("Authorization", client.bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
