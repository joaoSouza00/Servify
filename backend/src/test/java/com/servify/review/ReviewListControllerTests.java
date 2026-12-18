package com.servify.review;

import static org.hamcrest.Matchers.hasSize;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
class ReviewListControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void listaSemLoginDaMaisRecenteParaAMaisAntiga() throws Exception {
        String slug = providerSlug();
        review(slug, 5, "Primeira");
        review(slug, 3, "Segunda");

        mockMvc.perform(get("/api/providers/" + slug + "/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].comment").value("Segunda"))
                .andExpect(jsonPath("$.content[0].rating").value(3))
                .andExpect(jsonPath("$.content[0].authorName").value("Carlos S."))
                .andExpect(jsonPath("$.content[1].comment").value("Primeira"))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void listaEhPaginada() throws Exception {
        String slug = providerSlug();
        for (int i = 0; i < 3; i++) {
            review(slug, 4, null);
        }

        mockMvc.perform(get("/api/providers/" + slug + "/reviews").param("size", "2"))
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.last").value(false));
        mockMvc.perform(get("/api/providers/" + slug + "/reviews").param("size", "2").param("page", "1"))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.last").value(true));
        mockMvc.perform(get("/api/providers/" + slug + "/reviews").param("size", "1000"))
                .andExpect(jsonPath("$.size").value(ReviewService.MAX_PAGE_SIZE));
    }

    @Test
    void resumoTrazADistribuicaoDe5a1Estrela() throws Exception {
        String slug = providerSlug();
        review(slug, 5, null);
        review(slug, 5, null);
        review(slug, 2, null);

        mockMvc.perform(get("/api/providers/" + slug + "/reviews/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ratingAvg").value(4.0))
                .andExpect(jsonPath("$.ratingCount").value(3))
                .andExpect(jsonPath("$.distribution", hasSize(5)))
                .andExpect(jsonPath("$.distribution[0].stars").value(5))
                .andExpect(jsonPath("$.distribution[0].count").value(2))
                .andExpect(jsonPath("$.distribution[1].count").value(0))
                .andExpect(jsonPath("$.distribution[3].stars").value(2))
                .andExpect(jsonPath("$.distribution[3].count").value(1))
                .andExpect(jsonPath("$.distribution[4].count").value(0));
    }

    @Test
    void prestadorSemAvaliacoesTemResumoZerado() throws Exception {
        mockMvc.perform(get("/api/providers/" + providerSlug() + "/reviews/summary"))
                .andExpect(jsonPath("$.ratingCount").value(0))
                .andExpect(jsonPath("$.distribution[0].count").value(0));
    }

    @Test
    void avaliacaoDeContaExcluidaContinuaComoUsuarioRemovido() throws Exception {
        String slug = providerSlug();
        Account client = review(slug, 5, "Muito bom");
        jdbc.update("update users set deleted_at = now() where email = ?", client.email());

        mockMvc.perform(get("/api/providers/" + slug + "/reviews"))
                .andExpect(jsonPath("$.content[0].authorName").value(AuthorName.REMOVED))
                .andExpect(jsonPath("$.content[0].comment").value("Muito bom"));
    }

    @Test
    void prestadorInexistenteRecebe404() throws Exception {
        mockMvc.perform(get("/api/providers/nao-existe-xyz/reviews"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/providers/nao-existe-xyz/reviews/summary"))
                .andExpect(status().isNotFound());
    }

    private String providerSlug() throws Exception {
        return TestAccounts.slugOf(mockMvc, TestAccounts.registerProviderWithProfile(mockMvc));
    }

    private Account review(String slug, int rating, String comment) throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        String body = comment == null
                ? "{\"rating\": %d}".formatted(rating)
                : "{\"rating\": %d, \"comment\": \"%s\"}".formatted(rating, comment);
        mockMvc.perform(post("/api/providers/" + slug + "/reviews")
                        .header("Authorization", client.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
        return client;
    }
}
