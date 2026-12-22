package com.servify.search;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class SearchControllerTests {

    private static final int ENCANADOR = 2;
    private static final int DIARISTA = 7;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    /** Cada teste usa uma cidade só dele, porque o banco é compartilhado entre as classes. */
    private final String city = "Cidade " + UUID.randomUUID().toString().substring(0, 8);

    @Test
    void ignoraAcentoEMaiusculas() throws Exception {
        provider("Elétrica Souza", TestPosts.ELETRICISTA, null);

        search("q", "ELETRICA souza")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].professionalName", contains("Elétrica Souza")));
    }

    @Test
    void encontraPelaBioPelaCategoriaEPelasPublicacoes() throws Exception {
        provider("Ana Reformas", TestPosts.PINTOR, "Restauração de casarões antigos.");
        provider("Bruno Hidráulica", ENCANADOR, null);
        Account withPost = provider("Carla Serviços", TestPosts.PINTOR, null);
        TestPosts.create(mockMvc, withPost);

        search("q", "casaroes").andExpect(jsonPath("$.content[*].professionalName", contains("Ana Reformas")));
        search("q", "encanador").andExpect(jsonPath("$.content[*].professionalName", contains("Bruno Hidráulica")));
        search("q", "fachada com textura")
                .andExpect(jsonPath("$.content[*].professionalName", contains("Carla Serviços")))
                .andExpect(jsonPath("$.content[0].coverUrl").isNotEmpty());
    }

    @Test
    void encontraPelosSinonimosDaProfissao() throws Exception {
        provider("Limpa Tudo", DIARISTA, null);
        provider("Pinta Tudo", TestPosts.PINTOR, null);

        search("q", "faxina").andExpect(jsonPath("$.content[*].professionalName", contains("Limpa Tudo")));
    }

    @Test
    void ordenaPorNotaEDepoisPelaQuantidadeDeAvaliacoes() throws Exception {
        Account fiveOnce = provider("Prestador A", TestPosts.PINTOR, null);
        Account fiveTwice = provider("Prestador B", TestPosts.PINTOR, null);
        Account four = provider("Prestador C", TestPosts.PINTOR, null);
        rate(fiveOnce, 5);
        rate(fiveTwice, 5);
        rate(fiveTwice, 5);
        rate(four, 4);

        search().andExpect(jsonPath("$.content[*].professionalName",
                contains("Prestador B", "Prestador A", "Prestador C")));
    }

    @Test
    void filtrosSaoCombinaveis() throws Exception {
        Account good = provider("Pintor Bom", TestPosts.PINTOR, null);
        Account weak = provider("Pintor Iniciante", TestPosts.PINTOR, null);
        provider("Encanador Bom", ENCANADOR, null);
        rate(good, 5);
        rate(weak, 3);

        search("categoryId", String.valueOf(TestPosts.PINTOR), "minRating", "4.5")
                .andExpect(jsonPath("$.content[*].professionalName", contains("Pintor Bom")));
    }

    @Test
    void cidadeTambemProcuraNoBairro() throws Exception {
        String neighborhood = "Bairro " + UUID.randomUUID().toString().substring(0, 8);
        createProvider("Maria Pinturas", TestPosts.PINTOR, null, "Outra Cidade", neighborhood);

        mockMvc.perform(get("/api/providers").param("location", neighborhood.toLowerCase()))
                .andExpect(jsonPath("$.content[*].professionalName", contains("Maria Pinturas")));
    }

    @Test
    void perfilIncompletoEContaExcluidaFicamDeFora() throws Exception {
        Account incomplete = TestAccounts.register(mockMvc, "PROVIDER");
        saveProfile(incomplete, "Sem Foto", TestPosts.PINTOR, null, city, null);
        Account removed = provider("Conta Removida", TestPosts.PINTOR, null);
        jdbc.update("update users set deleted_at = now() where email = ?", removed.email());
        provider("Visível", TestPosts.PINTOR, null);

        search().andExpect(jsonPath("$.content[*].professionalName", contains("Visível")));
    }

    @Test
    void semResultadoDevolveListaVazia() throws Exception {
        provider("Alguém", TestPosts.PINTOR, null);

        search("q", "piscina aquecida")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void curingasDoLikeNaoValemComoBusca() throws Exception {
        provider("Alguém", TestPosts.PINTOR, null);

        search("q", "_").andExpect(jsonPath("$.content", hasSize(0)));
        search("q", "%").andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void paginaTemNoMaximo50Itens() throws Exception {
        mockMvc.perform(get("/api/providers").param("size", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(SearchService.MAX_PAGE_SIZE));
    }

    private ResultActions search(String... params) throws Exception {
        var request = get("/api/providers").param("location", city);
        for (int i = 0; i < params.length; i += 2) {
            request.param(params[i], params[i + 1]);
        }
        return mockMvc.perform(request);
    }

    private Account provider(String name, int categoryId, String bio) throws Exception {
        return createProvider(name, categoryId, bio, city, null);
    }

    private Account createProvider(String name, int categoryId, String bio, String providerCity, String neighborhood)
            throws Exception {
        Account account = TestAccounts.register(mockMvc, "PROVIDER");
        saveProfile(account, name, categoryId, bio, providerCity, neighborhood);
        mockMvc.perform(multipart(HttpMethod.PUT, "/api/me/provider-profile/avatar")
                        .file(TestImages.file("avatar", "foto.png", TestImages.png()))
                        .header("Authorization", account.bearer()))
                .andExpect(status().isOk());
        return account;
    }

    private void saveProfile(Account account, String name, int categoryId, String bio, String providerCity,
            String neighborhood) throws Exception {
        String body = """
                {"professionalName": "%s", "categoryId": %d, "city": "%s", "neighborhood": %s,
                 "bio": %s, "whatsapp": "51999998888"}
                """.formatted(name, categoryId, providerCity, json(neighborhood), json(bio));
        mockMvc.perform(put("/api/me/provider-profile")
                        .header("Authorization", account.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }

    private void rate(Account provider, int rating) throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        mockMvc.perform(post("/api/providers/" + TestAccounts.slugOf(mockMvc, provider) + "/reviews")
                        .header("Authorization", client.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\": %d}".formatted(rating)))
                .andExpect(status().isCreated());
    }

    private static String json(String value) {
        return value == null ? "null" : "\"" + value + "\"";
    }
}
