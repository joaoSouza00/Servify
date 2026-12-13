package com.servify;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Cria contas pela própria API para os testes de integração. */
public final class TestAccounts {

    public static final String PASSWORD = "senhaForte1";

    private TestAccounts() {
    }

    public record Account(String email, String accessToken) {

        public String bearer() {
            return "Bearer " + accessToken;
        }
    }

    public static Account register(MockMvc mockMvc, String role) throws Exception {
        String email = uniqueEmail();
        String body = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Carlos Souza", "email": "%s", "password": "%s", "role": "%s"}
                                """.formatted(email, PASSWORD, role)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return new Account(email, JsonPath.read(body, "$.accessToken"));
    }

    /** Prestador com o perfil profissional salvo (categoria Pintor, sem foto). */
    public static Account registerProviderWithProfile(MockMvc mockMvc) throws Exception {
        Account provider = register(mockMvc, "PROVIDER");
        mockMvc.perform(put("/api/me/provider-profile")
                        .header("Authorization", provider.bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"professionalName": "Carlos %s", "categoryId": 3, "city": "Porto Alegre",
                                 "whatsapp": "51999998888"}
                                """.formatted(UUID.randomUUID().toString().substring(0, 8))))
                .andExpect(status().isOk());
        return provider;
    }

    public static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@teste.com";
    }
}
