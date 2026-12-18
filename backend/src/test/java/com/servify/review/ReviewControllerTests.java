package com.servify.review;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.servify.IntegrationTest;
import com.servify.TestAccounts;
import com.servify.TestAccounts.Account;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class ReviewControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void clienteAvaliaEAMediaDoPrestadorEhAtualizada() throws Exception {
        String slug = providerSlug();

        review(TestAccounts.register(mockMvc, "CLIENT"), slug, 5, "Trabalho caprichado, recomendo!")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.comment").value("Trabalho caprichado, recomendo!"))
                .andExpect(jsonPath("$.authorName").value("Carlos S."));
        review(TestAccounts.register(mockMvc, "CLIENT"), slug, 4, null)
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/providers/" + slug))
                .andExpect(jsonPath("$.ratingAvg").value(4.5))
                .andExpect(jsonPath("$.ratingCount").value(2));
    }

    @Test
    void mediaTemUmaCasaDecimal() throws Exception {
        String slug = providerSlug();
        review(TestAccounts.register(mockMvc, "CLIENT"), slug, 5, null);
        review(TestAccounts.register(mockMvc, "CLIENT"), slug, 4, null);
        review(TestAccounts.register(mockMvc, "CLIENT"), slug, 4, null);

        mockMvc.perform(get("/api/providers/" + slug))
                .andExpect(jsonPath("$.ratingAvg").value(4.3));
    }

    @Test
    void segundaAvaliacaoDoMesmoClienteRecebe409() throws Exception {
        String slug = providerSlug();
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        review(client, slug, 5, null).andExpect(status().isCreated());

        review(client, slug, 3, null)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Você já avaliou este profissional. Edite a sua avaliação para mudar a nota."));
        mockMvc.perform(get("/api/providers/" + slug))
                .andExpect(jsonPath("$.ratingCount").value(1));
    }

    @Test
    void notaPrecisaSerDe1a5() throws Exception {
        String slug = providerSlug();
        Account client = TestAccounts.register(mockMvc, "CLIENT");

        review(client, slug, 0, null).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("rating"));
        review(client, slug, 6, null).andExpect(status().isBadRequest());
        send(client, slug, "{\"comment\": \"sem nota\"}").andExpect(status().isBadRequest());
    }

    @Test
    void comentarioTemNoMaximo500Caracteres() throws Exception {
        review(TestAccounts.register(mockMvc, "CLIENT"), providerSlug(), 5, "a".repeat(501))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("comment"));
    }

    @Test
    void comentarioEmBrancoNaoEhGuardado() throws Exception {
        review(TestAccounts.register(mockMvc, "CLIENT"), providerSlug(), 5, "   ")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.comment").doesNotExist());
    }

    @Test
    void prestadorNaoAvalia() throws Exception {
        review(TestAccounts.register(mockMvc, "PROVIDER"), providerSlug(), 5, null)
                .andExpect(status().isForbidden());
    }

    @Test
    void semLoginRecebe401() throws Exception {
        mockMvc.perform(post("/api/providers/" + providerSlug() + "/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\": 5}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void prestadorInexistenteRecebe404() throws Exception {
        review(TestAccounts.register(mockMvc, "CLIENT"), "nao-existe-xyz", 5, null)
                .andExpect(status().isNotFound());
    }

    private String providerSlug() throws Exception {
        return TestAccounts.slugOf(mockMvc, TestAccounts.registerProviderWithProfile(mockMvc));
    }

    private ResultActions review(Account client, String slug, int rating, String comment) throws Exception {
        String body = comment == null
                ? "{\"rating\": %d}".formatted(rating)
                : "{\"rating\": %d, \"comment\": \"%s\"}".formatted(rating, comment);
        return send(client, slug, body);
    }

    private ResultActions send(Account client, String slug, String body) throws Exception {
        return mockMvc.perform(post("/api/providers/" + slug + "/reviews")
                .header("Authorization", client.bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
