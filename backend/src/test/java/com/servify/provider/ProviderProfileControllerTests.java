package com.servify.provider;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.servify.IntegrationTest;
import com.servify.TestAccounts;
import com.servify.TestAccounts.Account;
import com.servify.TestImages;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

@IntegrationTest
class ProviderProfileControllerTests {

    private static final String URL = "/api/me/provider-profile";
    private static final short PINTOR = 3;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listaAsCategoriasSemLogin() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(107)))
                .andExpect(jsonPath("$[0].name").value("Adestrador"))
                .andExpect(jsonPath("$[?(@.name == 'Diarista')].keywords", hasItem(containsString("faxina"))))
                .andExpect(jsonPath("$[?(@.featured == true)]", hasSize(12)));
    }

    @Test
    void perfilAindaNaoSalvoVemVazioComONomeDaConta() throws Exception {
        Account provider = TestAccounts.register(mockMvc, "PROVIDER");

        mockMvc.perform(get(URL).header("Authorization", provider.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(false))
                .andExpect(jsonPath("$.professionalName").value("Carlos Souza"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    void salvaOPerfilNormalizaOWhatsAppEGeraOSlug() throws Exception {
        Account provider = TestAccounts.register(mockMvc, "PROVIDER");
        String name = "Reformas " + UUID.randomUUID().toString().substring(0, 8);

        save(provider, profile(name, "(51) 99999-8888"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(true))
                .andExpect(jsonPath("$.slug").value(SlugGenerator.fromName(name)))
                .andExpect(jsonPath("$.whatsapp").value("+5551999998888"))
                .andExpect(jsonPath("$.categoryName").value("Pintor"))
                .andExpect(jsonPath("$.completed").value(false)); // sem foto ainda (RN05)
    }

    @Test
    void slugRepetidoRecebeSufixo() throws Exception {
        String name = "Pintura Ágil " + UUID.randomUUID().toString().substring(0, 8);
        String base = SlugGenerator.fromName(name);

        save(TestAccounts.register(mockMvc, "PROVIDER"), profile(name, "51999998888"))
                .andExpect(jsonPath("$.slug").value(base));
        save(TestAccounts.register(mockMvc, "PROVIDER"), profile(name, "51999998888"))
                .andExpect(jsonPath("$.slug").value(base + "-2"));
    }

    @Test
    void recusaWhatsAppInvalido() throws Exception {
        save(TestAccounts.register(mockMvc, "PROVIDER"), profile("Carlos Reformas", "(51) 3333-4444"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("whatsapp"));
    }

    @Test
    void recusaCategoriaInexistente() throws Exception {
        String body = """
                {"professionalName": "Carlos", "categoryId": 999, "city": "Porto Alegre", "whatsapp": "51999998888"}
                """;
        save(TestAccounts.register(mockMvc, "PROVIDER"), body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("categoryId"));
    }

    @Test
    void clienteRecebe403() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");

        mockMvc.perform(get(URL).header("Authorization", client.bearer()))
                .andExpect(status().isForbidden());
        save(client, profile("Carlos Reformas", "51999998888"))
                .andExpect(status().isForbidden());
    }

    @Test
    void semTokenRecebe401() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());
    }

    @Test
    void fotoDePerfilCompletaOPerfil() throws Exception {
        Account provider = TestAccounts.registerProviderWithProfile(mockMvc);

        uploadAvatar(provider, TestImages.png())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avatarUrl", startsWith("/uploads/avatars/")))
                .andExpect(jsonPath("$.completed").value(true)); // RN05

        uploadAvatar(provider, TestImages.jpeg())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avatarUrl", endsWith(".jpg")));
    }

    @Test
    void fotoDePerfilExigePerfilSalvo() throws Exception {
        uploadAvatar(TestAccounts.register(mockMvc, "PROVIDER"), TestImages.png())
                .andExpect(status().isConflict());
    }

    @Test
    void fotoDePerfilRecusaFormatoInvalido() throws Exception {
        uploadAvatar(TestAccounts.registerProviderWithProfile(mockMvc), "texto".getBytes())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("avatar"));
    }

    private ResultActions uploadAvatar(Account account, byte[] content) throws Exception {
        MockMultipartHttpServletRequestBuilder request = multipart(HttpMethod.PUT, URL + "/avatar");
        request.file(TestImages.file("avatar", "foto", content));
        request.header("Authorization", account.bearer());
        return mockMvc.perform(request);
    }

    private ResultActions save(Account account, String body) throws Exception {
        return mockMvc.perform(put(URL)
                .header("Authorization", account.bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private static String profile(String name, String whatsapp) {
        return """
                {"professionalName": "%s", "categoryId": %d, "city": "Porto Alegre",
                 "neighborhood": "Menino Deus", "whatsapp": "%s", "bio": "Pintura residencial."}
                """.formatted(name, PINTOR, whatsapp);
    }
}
