package com.servify.post;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.servify.IntegrationTest;
import com.servify.TestAccounts;
import com.servify.TestAccounts.Account;
import com.servify.TestImages;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

@IntegrationTest
class PostControllerTests {

    private static final String DESCRIPTION = "Pintura de teto com sancas e parede de destaque.";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void criaPublicacaoComAsImagensNaOrdemEnviada() throws Exception {
        Account provider = TestAccounts.registerProviderWithProfile(mockMvc);
        MockMultipartHttpServletRequestBuilder request = request();
        request.file(TestImages.file("images", "capa.jpg", TestImages.jpeg()));
        request.file(TestImages.file("images", "parede.png", TestImages.png()));
        request.param("priceMin", "800");
        request.param("priceMax", "2000");

        String body = create(provider, request)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/posts/")))
                .andExpect(jsonPath("$.description").value(DESCRIPTION))
                .andExpect(jsonPath("$.categoryName").value("Pintor"))
                .andExpect(jsonPath("$.images", hasSize(2)))
                .andExpect(jsonPath("$.images[0].position").value(0))
                .andExpect(jsonPath("$.images[0].url", startsWith("/uploads/posts/")))
                .andExpect(jsonPath("$.images[0].url", endsWith(".jpg")))
                .andExpect(jsonPath("$.images[1].url", endsWith(".png")))
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.id");

        mockMvc.perform(get("/api/posts/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.images", hasSize(2)))
                .andExpect(jsonPath("$.provider.whatsapp").value("+5551999998888"))
                .andExpect(jsonPath("$.provider.ratingCount").value(0));
        mockMvc.perform(get("/api/me/posts").header("Authorization", provider.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(id));
    }

    @Test
    void precoEhOpcional() throws Exception {
        MockMultipartHttpServletRequestBuilder request = request();
        request.file(TestImages.file("images", "a.webp", TestImages.webp()));

        create(TestAccounts.registerProviderWithProfile(mockMvc), request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.priceMin").doesNotExist());
    }

    @Test
    void recusaPublicacaoSemImagem() throws Exception {
        create(TestAccounts.registerProviderWithProfile(mockMvc), request())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("images"));
    }

    @Test
    void recusaMaisDeCincoImagens() throws Exception {
        MockMultipartHttpServletRequestBuilder request = request();
        for (int i = 0; i < 6; i++) {
            request.file(TestImages.file("images", i + ".png", TestImages.png()));
        }

        create(TestAccounts.registerProviderWithProfile(mockMvc), request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].message").value("Envie no máximo 5 imagens."));
    }

    @Test
    void recusaImagemAcimaDe5MB() throws Exception {
        MockMultipartHttpServletRequestBuilder request = request();
        request.file(TestImages.file("images", "grande.png", Arrays.copyOf(TestImages.png(), 5 * 1024 * 1024 + 1)));

        create(TestAccounts.registerProviderWithProfile(mockMvc), request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].message").value("Cada imagem deve ter no máximo 5 MB."));
    }

    @Test
    void recusaArquivoQueNaoEhImagemMesmoComExtensaoJpg() throws Exception {
        MockMultipartHttpServletRequestBuilder request = request();
        request.file(TestImages.file("images", "falsa.jpg", "não sou uma imagem".getBytes(StandardCharsets.UTF_8)));

        create(TestAccounts.registerProviderWithProfile(mockMvc), request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].message").value("Formato inválido. Use JPEG, PNG ou WEBP."));
    }

    @Test
    void recusaPrecoMinimoMaiorQueOMaximo() throws Exception {
        MockMultipartHttpServletRequestBuilder request = request();
        request.file(TestImages.file("images", "a.png", TestImages.png()));
        request.param("priceMin", "2000");
        request.param("priceMax", "800");

        create(TestAccounts.registerProviderWithProfile(mockMvc), request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("priceMax"));
    }

    @Test
    void recusaDescricaoCurta() throws Exception {
        MockMultipartHttpServletRequestBuilder request = multipart("/api/posts");
        request.file(TestImages.file("images", "a.png", TestImages.png()));
        request.param("description", "curta");
        request.param("categoryId", "3");

        create(TestAccounts.registerProviderWithProfile(mockMvc), request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("description"));
    }

    @Test
    void prestadorSemPerfilRecebe409() throws Exception {
        MockMultipartHttpServletRequestBuilder request = request();
        request.file(TestImages.file("images", "a.png", TestImages.png()));

        create(TestAccounts.register(mockMvc, "PROVIDER"), request)
                .andExpect(status().isConflict());
    }

    @Test
    void clienteRecebe403() throws Exception {
        MockMultipartHttpServletRequestBuilder request = request();
        request.file(TestImages.file("images", "a.png", TestImages.png()));

        create(TestAccounts.register(mockMvc, "CLIENT"), request)
                .andExpect(status().isForbidden());
    }

    @Test
    void publicacaoInexistenteRecebe404() throws Exception {
        mockMvc.perform(get("/api/posts/" + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    private static MockMultipartHttpServletRequestBuilder request() {
        MockMultipartHttpServletRequestBuilder request = multipart("/api/posts");
        request.param("description", DESCRIPTION);
        request.param("categoryId", "3");
        return request;
    }

    private ResultActions create(Account account, MockMultipartHttpServletRequestBuilder request) throws Exception {
        request.header("Authorization", account.bearer());
        return mockMvc.perform(request);
    }
}
