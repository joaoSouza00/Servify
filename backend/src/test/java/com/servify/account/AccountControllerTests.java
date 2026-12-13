package com.servify.account;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.servify.IntegrationTest;
import com.servify.TestAccounts;
import com.servify.TestAccounts.Account;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class AccountControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void mostraOsDadosDaConta() throws Exception {
        Account account = TestAccounts.register(mockMvc, "CLIENT");

        mockMvc.perform(get("/api/me").header("Authorization", account.bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(account.email()))
                .andExpect(jsonPath("$.role").value("CLIENT"));
    }

    @Test
    void editaNomeEEmail() throws Exception {
        Account account = TestAccounts.register(mockMvc, "CLIENT");
        String newEmail = TestAccounts.uniqueEmail();

        update(account, "Carlos Lima", newEmail.toUpperCase())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Carlos Lima"))
                .andExpect(jsonPath("$.email").value(newEmail));
    }

    @Test
    void recusaEmailDeOutraConta() throws Exception {
        Account other = TestAccounts.register(mockMvc, "CLIENT");
        Account account = TestAccounts.register(mockMvc, "CLIENT");

        update(account, "Carlos", other.email())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("E-mail já cadastrado."));
    }

    @Test
    void manterOProprioEmailNaoEhConflito() throws Exception {
        Account account = TestAccounts.register(mockMvc, "CLIENT");

        update(account, "Carlos", account.email()).andExpect(status().isOk());
    }

    @Test
    void trocaASenhaComASenhaAtualCorreta() throws Exception {
        Account account = TestAccounts.register(mockMvc, "CLIENT");

        changePassword(account, TestAccounts.PASSWORD, "novaSenha2")
                .andExpect(status().isOk())
                .andExpect(cookie().exists("refresh_token"));

        login(account.email(), "novaSenha2").andExpect(status().isOk());
        login(account.email(), TestAccounts.PASSWORD).andExpect(status().isUnauthorized());
    }

    @Test
    void recusaSenhaAtualIncorreta() throws Exception {
        Account account = TestAccounts.register(mockMvc, "CLIENT");

        changePassword(account, "senhaErrada9", "novaSenha2")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("currentPassword"))
                .andExpect(jsonPath("$.errors[0].message").value("Senha atual incorreta."));
    }

    @Test
    void novaSenhaSegueARegraDeSenha() throws Exception {
        Account account = TestAccounts.register(mockMvc, "CLIENT");

        changePassword(account, TestAccounts.PASSWORD, "fraca")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("newPassword"));
    }

    private ResultActions update(Account account, String name, String email) throws Exception {
        return mockMvc.perform(patch("/api/me")
                .header("Authorization", account.bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "%s", "email": "%s"}
                        """.formatted(name, email)));
    }

    private ResultActions changePassword(Account account, String current, String next) throws Exception {
        return mockMvc.perform(put("/api/me/password")
                .header("Authorization", account.bearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"currentPassword": "%s", "newPassword": "%s"}
                        """.formatted(current, next)));
    }

    private ResultActions login(String email, String password) throws Exception {
        return mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email": "%s", "password": "%s"}
                        """.formatted(email, password)));
    }
}
