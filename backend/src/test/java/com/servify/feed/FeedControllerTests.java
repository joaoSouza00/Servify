package com.servify.feed;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.servify.IntegrationTest;
import com.servify.TestAccounts;
import com.servify.TestAccounts.Account;
import com.servify.TestImages;
import com.servify.TestPosts;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
class FeedControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void feedEhPublicoEMostraOCardComDadosDoPrestador() throws Exception {
        Account provider = TestAccounts.registerCompleteProvider(mockMvc);
        String id = TestPosts.create(mockMvc, provider,
                TestImages.file("images", "capa.jpg", TestImages.jpeg()),
                TestImages.file("images", "outra.png", TestImages.png()));

        mockMvc.perform(get("/api/feed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(id))
                .andExpect(jsonPath("$.content[0].categoryName").value("Pintor"))
                .andExpect(jsonPath("$.content[0].imageCount").value(2))
                .andExpect(jsonPath("$.content[0].coverUrl", endsWith(".jpg")))
                .andExpect(jsonPath("$.content[0].provider.slug").value(TestAccounts.slugOf(mockMvc, provider)))
                .andExpect(jsonPath("$.content[0].provider.whatsapp").value("+5551999998888"))
                .andExpect(jsonPath("$.content[0].provider.ratingCount").value(0));
    }

    @Test
    void mostraApenasPrestadoresComPerfilCompleto() throws Exception {
        String complete = TestPosts.create(mockMvc, TestAccounts.registerCompleteProvider(mockMvc));
        String incomplete = TestPosts.create(mockMvc, TestAccounts.registerProviderWithProfile(mockMvc));

        mockMvc.perform(get("/api/feed").param("size", "50"))
                .andExpect(jsonPath("$.content[*].id", hasItem(complete)))
                .andExpect(jsonPath("$.content[*].id", not(hasItem(incomplete))));
    }

    @Test
    void ordenaDaMaisRecenteParaAMaisAntiga() throws Exception {
        Account provider = TestAccounts.registerCompleteProvider(mockMvc);
        String older = TestPosts.create(mockMvc, provider);
        String newer = TestPosts.create(mockMvc, provider);

        mockMvc.perform(get("/api/feed"))
                .andExpect(jsonPath("$.content[0].id").value(newer))
                .andExpect(jsonPath("$.content[1].id").value(older));
    }

    @Test
    void paginaTemNoMaximo50Itens() throws Exception {
        mockMvc.perform(get("/api/feed").param("size", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(FeedService.MAX_PAGE_SIZE));
    }

    @Test
    void filtraPorCategoria() throws Exception {
        Account provider = TestAccounts.registerCompleteProvider(mockMvc);
        String eletrica = TestPosts.create(mockMvc, provider, TestPosts.ELETRICISTA);
        String pintura = TestPosts.create(mockMvc, provider, TestPosts.PINTOR);

        mockMvc.perform(get("/api/feed").param("categoryId", String.valueOf(TestPosts.ELETRICISTA)).param("size", "50"))
                .andExpect(jsonPath("$.content[*].id", hasItem(eletrica)))
                .andExpect(jsonPath("$.content[*].id", not(hasItem(pintura))))
                .andExpect(jsonPath("$.content[*].categoryName", everyItem(is("Eletricista"))));
    }

    @Test
    void filtraPorCidadeSemDiferenciarAcentosEMaiusculas() throws Exception {
        String viamao = TestPosts.create(mockMvc, providerIn("Viamão"));
        String portoAlegre = TestPosts.create(mockMvc, providerIn("Porto Alegre"));

        mockMvc.perform(get("/api/feed").param("city", "VIAMAO").param("size", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id", hasItem(viamao)))
                .andExpect(jsonPath("$.content[*].id", not(hasItem(portoAlegre))));
    }

    @Test
    void cidadeNaoProcuraNoBairro() throws Exception {
        Account provider = providerIn("Porto Alegre");
        jdbc.update("update provider_profiles set neighborhood = 'Canoas' where slug = ?",
                TestAccounts.slugOf(mockMvc, provider));
        String id = TestPosts.create(mockMvc, provider);

        mockMvc.perform(get("/api/feed").param("city", "Canoas").param("size", "50"))
                .andExpect(jsonPath("$.content[*].id", not(hasItem(id))));
    }

    @Test
    void listaCadaCidadeUmaVezESoAsQueTemPublicacao() throws Exception {
        TestPosts.create(mockMvc, providerIn("Gravataí"));
        TestPosts.create(mockMvc, providerIn("gravatai"));
        providerIn("Cidade Sem Post");

        mockMvc.perform(get("/api/feed/cities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@ =~ /gravata[ií]/i)]", hasSize(1)))
                .andExpect(jsonPath("$", not(hasItem("Cidade Sem Post"))));
    }

    private Account providerIn(String city) throws Exception {
        Account provider = TestAccounts.registerCompleteProvider(mockMvc);
        jdbc.update("update provider_profiles set city = ? where slug = ?",
                city, TestAccounts.slugOf(mockMvc, provider));
        return provider;
    }

    @Test
    void publicacaoExcluidaEContaExcluidaNaoAparecem() throws Exception {
        Account provider = TestAccounts.registerCompleteProvider(mockMvc);
        String removedPost = TestPosts.create(mockMvc, provider);
        jdbc.update("update posts set deleted_at = now() where id = ?", UUID.fromString(removedPost));

        Account removedAccount = TestAccounts.registerCompleteProvider(mockMvc);
        String postOfRemovedAccount = TestPosts.create(mockMvc, removedAccount);
        jdbc.update("update users set deleted_at = now() where email = ?", removedAccount.email());

        mockMvc.perform(get("/api/feed").param("size", "50"))
                .andExpect(jsonPath("$.content[*].id", not(hasItem(removedPost))))
                .andExpect(jsonPath("$.content[*].id", not(hasItem(postOfRemovedAccount))));
        mockMvc.perform(get("/api/posts/" + postOfRemovedAccount))
                .andExpect(status().isNotFound());
    }
}
