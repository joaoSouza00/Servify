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
class MyReviewsControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void clienteVeAsAvaliacoesQueFezComOPrestador() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        String first = providerSlug();
        String second = providerSlug();
        review(client, first, 3);
        review(client, second, 5);

        mockMvc.perform(get("/api/me/reviews").header("Authorization", client.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].rating").value(5))
                .andExpect(jsonPath("$.content[0].provider.slug").value(second))
                .andExpect(jsonPath("$.content[1].provider.slug").value(first));
    }

    @Test
    void prestadorComContaExcluidaSaiDaLista() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        Account provider = TestAccounts.registerProviderWithProfile(mockMvc);
        review(client, TestAccounts.slugOf(mockMvc, provider), 4);
        jdbc.update("update users set deleted_at = now() where email = ?", provider.email());

        mockMvc.perform(get("/api/me/reviews").header("Authorization", client.bearer()))
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void exigeLogin() throws Exception {
        mockMvc.perform(get("/api/me/reviews")).andExpect(status().isUnauthorized());
    }

    private String providerSlug() throws Exception {
        return TestAccounts.slugOf(mockMvc, TestAccounts.registerProviderWithProfile(mockMvc));
    }

    private void review(Account client, String slug, int rating) throws Exception {
        mockMvc.perform(post("/api/providers/" + slug + "/reviews")
                        .header("Authorization", client.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\": %d}".formatted(rating)))
                .andExpect(status().isCreated());
    }
}
