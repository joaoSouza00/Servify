package com.servify.post;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.servify.IntegrationTest;
import com.servify.TestAccounts;
import com.servify.TestAccounts.Account;
import com.servify.TestImages;
import com.servify.TestPosts;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

@IntegrationTest
class EditPostControllerTests {

    private static final String NEW_DESCRIPTION = "Pintura de teto com gesso e sanca iluminada.";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void editaTextoPrecoECategoriaMantendoAsFotos() throws Exception {
        Account provider = TestAccounts.registerProviderWithProfile(mockMvc);
        String id = TestPosts.create(mockMvc, provider);
        String photo = imageIds(id)[0];

        MockMultipartHttpServletRequestBuilder request = update(id, NEW_DESCRIPTION, TestPosts.ELETRICISTA);
        request.param("imageOrder", photo);
        request.param("priceMin", "300");
        request.param("priceMax", "900");

        send(provider, request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value(NEW_DESCRIPTION))
                .andExpect(jsonPath("$.categoryName").value("Eletricista"))
                .andExpect(jsonPath("$.priceMin").value(300))
                .andExpect(jsonPath("$.priceMax").value(900))
                .andExpect(jsonPath("$.images", hasSize(1)));
    }

    @Test
    void reordenaRemoveEAdicionaFotos() throws Exception {
        Account provider = TestAccounts.registerProviderWithProfile(mockMvc);
        String id = TestPosts.create(mockMvc, provider,
                TestImages.file("images", "a.jpg", TestImages.jpeg()),
                TestImages.file("images", "b.png", TestImages.png()));
        String[] photos = imageIds(id);

        // Fica: b (vira capa), uma foto nova em webp; a foto a sai.
        MockMultipartHttpServletRequestBuilder request = update(id, NEW_DESCRIPTION);
        request.param("imageOrder", photos[1], "new");
        request.file(TestImages.file("images", "c.webp", TestImages.webp()));

        send(provider, request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.images", hasSize(2)))
                .andExpect(jsonPath("$.images[0].position").value(0))
                .andExpect(jsonPath("$.images[0].url", endsWith(".png")))
                .andExpect(jsonPath("$.images[1].url", endsWith(".webp")));
    }

    @Test
    void recusaEdicaoSemFotos() throws Exception {
        Account provider = TestAccounts.registerProviderWithProfile(mockMvc);
        String id = TestPosts.create(mockMvc, provider);

        send(provider, update(id, NEW_DESCRIPTION))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("images"));
    }

    @Test
    void recusaPrecoMinimoMaiorQueOMaximo() throws Exception {
        Account provider = TestAccounts.registerProviderWithProfile(mockMvc);
        String id = TestPosts.create(mockMvc, provider);
        MockMultipartHttpServletRequestBuilder request = update(id, NEW_DESCRIPTION);
        request.param("imageOrder", imageIds(id)[0]);
        request.param("priceMin", "2000");
        request.param("priceMax", "800");

        send(provider, request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("priceMax"));
    }

    @Test
    void outroPrestadorNaoEditaNemExclui() throws Exception {
        String id = TestPosts.create(mockMvc, TestAccounts.registerProviderWithProfile(mockMvc));
        Account other = TestAccounts.registerProviderWithProfile(mockMvc);
        MockMultipartHttpServletRequestBuilder request = update(id, NEW_DESCRIPTION);
        request.param("imageOrder", imageIds(id)[0]);

        send(other, request).andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/posts/" + id).header("Authorization", other.bearer()))
                .andExpect(status().isForbidden());
    }

    @Test
    void clienteRecebe403() throws Exception {
        String id = TestPosts.create(mockMvc, TestAccounts.registerProviderWithProfile(mockMvc));
        Account client = TestAccounts.register(mockMvc, "CLIENT");

        mockMvc.perform(delete("/api/posts/" + id).header("Authorization", client.bearer()))
                .andExpect(status().isForbidden());
    }

    @Test
    void exclusaoEhLogica() throws Exception {
        Account provider = TestAccounts.registerCompleteProvider(mockMvc);
        String id = TestPosts.create(mockMvc, provider);
        String slug = TestAccounts.slugOf(mockMvc, provider);

        mockMvc.perform(delete("/api/posts/" + id).header("Authorization", provider.bearer()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/posts/" + id)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/providers/" + slug + "/posts"))
                .andExpect(jsonPath("$.content", hasSize(0)));
        mockMvc.perform(get("/api/feed").param("size", "50"))
                .andExpect(jsonPath("$.content[*].id", not(hasItem(id))));
        Integer kept = jdbc.queryForObject(
                "select count(*) from posts where id = ? and deleted_at is not null", Integer.class, UUID.fromString(id));
        assertThat(kept).isEqualTo(1);
    }

    @Test
    void publicacaoInexistenteOuExcluidaRecebe404() throws Exception {
        Account provider = TestAccounts.registerProviderWithProfile(mockMvc);
        String id = TestPosts.create(mockMvc, provider);
        mockMvc.perform(delete("/api/posts/" + id).header("Authorization", provider.bearer()));

        mockMvc.perform(delete("/api/posts/" + id).header("Authorization", provider.bearer()))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/posts/" + UUID.randomUUID()).header("Authorization", provider.bearer()))
                .andExpect(status().isNotFound());
    }

    private String[] imageIds(String postId) throws Exception {
        String body = mockMvc.perform(get("/api/posts/" + postId))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.<List<String>>read(body, "$.images[*].id").toArray(String[]::new);
    }

    private static MockMultipartHttpServletRequestBuilder update(String id, String description) {
        return update(id, description, TestPosts.PINTOR);
    }

    private static MockMultipartHttpServletRequestBuilder update(String id, String description, int categoryId) {
        MockMultipartHttpServletRequestBuilder request = multipart(HttpMethod.PUT, "/api/posts/" + id);
        request.param("description", description);
        request.param("categoryId", String.valueOf(categoryId));
        return request;
    }

    private ResultActions send(Account account, MockMultipartHttpServletRequestBuilder request) throws Exception {
        request.header("Authorization", account.bearer());
        return mockMvc.perform(request);
    }
}
