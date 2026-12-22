package com.servify.auth.password;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.servify.IntegrationTest;
import com.servify.RecordingPasswordResetMailer;
import com.servify.TestAccounts;
import com.servify.TestAccounts.Account;
import com.servify.auth.token.TokenHasher;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class PasswordResetTests {

    private static final String NEW_PASSWORD = "outraSenha2";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private RecordingPasswordResetMailer mailer;

    @Test
    void redefineASenhaPeloLink() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");

        forgot(client.email()).andExpect(status().isAccepted());
        reset(mailer.tokenFor(client.email()), NEW_PASSWORD).andExpect(status().isNoContent());

        login(client.email(), TestAccounts.PASSWORD).andExpect(status().isUnauthorized());
        login(client.email(), NEW_PASSWORD).andExpect(status().isOk());
    }

    @Test
    void emailComMaiusculasTambemRecebeOLink() throws Exception {
        Account client = TestAccounts.register(mockMvc, "PROVIDER");

        forgot(client.email().toUpperCase()).andExpect(status().isAccepted());

        assertThat(mailer.hasLinkFor(client.email())).isTrue();
    }

    @Test
    void emailSemContaRecebeAMesmaResposta() throws Exception {
        String email = TestAccounts.uniqueEmail();

        forgot(email).andExpect(status().isAccepted());

        assertThat(mailer.hasLinkFor(email)).isFalse();
    }

    @Test
    void oLinkSoPodeSerUsadoUmaVez() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        forgot(client.email());
        String token = mailer.tokenFor(client.email());

        reset(token, NEW_PASSWORD).andExpect(status().isNoContent());
        reset(token, "terceiraSenha3")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Link inválido"));
    }

    @Test
    void linkExpiradoNaoFunciona() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        forgot(client.email());
        String token = mailer.tokenFor(client.email());
        jdbc.update("update password_reset_tokens set expires_at = now() - interval '1 minute' where token_hash = ?",
                TokenHasher.sha256(token));

        reset(token, NEW_PASSWORD).andExpect(status().isBadRequest());
        login(client.email(), TestAccounts.PASSWORD).andExpect(status().isOk());
    }

    @Test
    void novoPedidoInvalidaOLinkAnterior() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        forgot(client.email());
        String first = mailer.tokenFor(client.email());
        forgot(client.email());
        String second = mailer.tokenFor(client.email());

        reset(first, NEW_PASSWORD).andExpect(status().isBadRequest());
        reset(second, NEW_PASSWORD).andExpect(status().isNoContent());
    }

    @Test
    void tokenInventadoNaoFunciona() throws Exception {
        reset("token-que-nao-existe", NEW_PASSWORD).andExpect(status().isBadRequest());
    }

    @Test
    void senhaNovaSegueARegraDeSenha() throws Exception {
        Account client = TestAccounts.register(mockMvc, "CLIENT");
        forgot(client.email());

        reset(mailer.tokenFor(client.email()), "fraca")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("newPassword"));
    }

    @Test
    void emailInvalidoRecebe400() throws Exception {
        forgot("nao-e-email").andExpect(status().isBadRequest());
    }

    private ResultActions forgot(String email) throws Exception {
        return mockMvc.perform(post("/api/auth/password/forgot")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\": \"%s\"}".formatted(email)));
    }

    private ResultActions reset(String token, String newPassword) throws Exception {
        return mockMvc.perform(post("/api/auth/password/reset")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\": \"%s\", \"newPassword\": \"%s\"}".formatted(token, newPassword)));
    }

    private ResultActions login(String email, String password) throws Exception {
        return mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\": \"%s\", \"password\": \"%s\"}".formatted(email, password)));
    }
}
