package com.servify;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

    public static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@teste.com";
    }
}
