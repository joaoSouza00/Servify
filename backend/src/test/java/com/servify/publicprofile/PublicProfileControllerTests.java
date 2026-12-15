package com.servify.publicprofile;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.servify.IntegrationTest;
import com.servify.TestAccounts;
import com.servify.TestAccounts.Account;
import com.servify.TestImages;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

@IntegrationTest
class PublicProfileControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void exibePerfilSemLoginESemDadosDaConta() throws Exception {
        Account provider = TestAccounts.registerProviderWithProfile(mockMvc);
        String slug = slugOf(provider);
        createPost(provider, TestImages.file("images", "a.png", TestImages.png()));
        createPost(provider, TestImages.file("images", "b.png", TestImages.png()));

        mockMvc.perform(get("/api/providers/" + slug))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value(slug))
                .andExpect(jsonPath("$.categoryName").value("Pintor"))
                .andExpect(jsonPath("$.city").value("Porto Alegre"))
                .andExpect(jsonPath("$.whatsapp").value("+5551999998888"))
                .andExpect(jsonPath("$.ratingAvg").value(0.0))
                .andExpect(jsonPath("$.ratingCount").value(0))
                .andExpect(jsonPath("$.postCount").value(2))
                .andExpect(jsonPath("$.email").doesNotExist());
    }

    @Test
    void perfilSemFotoTambemEhAcessivelPeloLink() throws Exception {
        String slug = slugOf(TestAccounts.registerProviderWithProfile(mockMvc));

        mockMvc.perform(get("/api/providers/" + slug))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avatarUrl").doesNotExist());
    }

    @Test
    void portfolioVemDoMaisRecenteParaOMaisAntigoComACapa() throws Exception {
        Account provider = TestAccounts.registerProviderWithProfile(mockMvc);
        String first = createPost(provider, TestImages.file("images", "a.jpg", TestImages.jpeg()));
        String second = createPost(provider,
                TestImages.file("images", "capa.png", TestImages.png()),
                TestImages.file("images", "outra.webp", TestImages.webp()));

        mockMvc.perform(get("/api/providers/" + slugOf(provider) + "/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].id").value(second))
                .andExpect(jsonPath("$.content[0].coverUrl", endsWith(".png")))
                .andExpect(jsonPath("$.content[1].id").value(first))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void portfolioEhPaginado() throws Exception {
        Account provider = TestAccounts.registerProviderWithProfile(mockMvc);
        for (int i = 0; i < 3; i++) {
            createPost(provider, TestImages.file("images", i + ".png", TestImages.png()));
        }
        String url = "/api/providers/" + slugOf(provider) + "/posts";

        mockMvc.perform(get(url).param("size", "2"))
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.last").value(false));
        mockMvc.perform(get(url).param("size", "2").param("page", "1"))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void tamanhoDePaginaTemLimite() throws Exception {
        String slug = slugOf(TestAccounts.registerProviderWithProfile(mockMvc));

        mockMvc.perform(get("/api/providers/" + slug + "/posts").param("size", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(PublicProfileService.MAX_PAGE_SIZE));
    }

    @Test
    void publicacaoExcluidaNaoApareceNoPerfil() throws Exception {
        Account provider = TestAccounts.registerProviderWithProfile(mockMvc);
        String kept = createPost(provider, TestImages.file("images", "a.png", TestImages.png()));
        String removed = createPost(provider, TestImages.file("images", "b.png", TestImages.png()));
        jdbc.update("update posts set deleted_at = now() where id = ?", UUID.fromString(removed));
        String slug = slugOf(provider);

        mockMvc.perform(get("/api/providers/" + slug))
                .andExpect(jsonPath("$.postCount").value(1));
        mockMvc.perform(get("/api/providers/" + slug + "/posts"))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(kept));
    }

    @Test
    void slugInexistenteRecebe404() throws Exception {
        mockMvc.perform(get("/api/providers/nao-existe-" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Perfil não encontrado."));
        mockMvc.perform(get("/api/providers/nao-existe-" + UUID.randomUUID() + "/posts"))
                .andExpect(status().isNotFound());
    }

    @Test
    void contaExcluidaRecebe404() throws Exception {
        Account provider = TestAccounts.registerProviderWithProfile(mockMvc);
        String slug = slugOf(provider);
        jdbc.update("update users set deleted_at = now() where email = ?", provider.email());

        mockMvc.perform(get("/api/providers/" + slug))
                .andExpect(status().isNotFound());
    }

    private String slugOf(Account account) throws Exception {
        String body = mockMvc.perform(get("/api/me/provider-profile").header("Authorization", account.bearer()))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.slug");
    }

    private String createPost(Account account, MockMultipartFile... images) throws Exception {
        MockMultipartHttpServletRequestBuilder request = multipart("/api/posts");
        for (MockMultipartFile image : images) {
            request.file(image);
        }
        request.param("description", "Pintura de fachada com textura.");
        request.param("categoryId", "3");
        request.header("Authorization", account.bearer());
        String body = mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }
}
