package com.servify.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.servify.IntegrationTest;
import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class AuthControllerTests {

    private static final String REGISTER_URL = "/api/auth/register";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Nested
    class Register {

        @Test
        void criaContaEDevolveTokens() throws Exception {
            String email = uniqueEmail();

            MvcResult result = register("  Maria Silva  ", "  " + email.toUpperCase() + " ", "senhaForte1", "PROVIDER")
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.accessToken", not(emptyString())))
                    .andExpect(jsonPath("$.tokenType").value("Bearer"))
                    .andExpect(jsonPath("$.expiresIn").value(900))
                    .andExpect(jsonPath("$.user.name").value("Maria Silva"))
                    .andExpect(jsonPath("$.user.email").value(email))
                    .andExpect(jsonPath("$.user.role").value("PROVIDER"))
                    .andExpect(jsonPath("$.user.password").doesNotExist())
                    .andExpect(jsonPath("$.user.passwordHash").doesNotExist())
                    .andExpect(cookie().httpOnly(RefreshTokenCookie.NAME, true))
                    .andExpect(cookie().secure(RefreshTokenCookie.NAME, true))
                    .andExpect(cookie().sameSite(RefreshTokenCookie.NAME, "Strict"))
                    .andExpect(cookie().path(RefreshTokenCookie.NAME, "/api/auth"))
                    .andReturn();

            String body = result.getResponse().getContentAsString();
            String userId = JsonPath.read(body, "$.user.id");

            // O JWT identifica o usuário e o papel, e é aceito pelo próprio decoder da API.
            Jwt jwt = jwtDecoder.decode(JsonPath.read(body, "$.accessToken"));
            assertThat(jwt.getSubject()).isEqualTo(userId);
            assertThat(jwt.getClaimAsString("role")).isEqualTo("PROVIDER");

            // RNF01: a senha é gravada só como hash BCrypt.
            Map<String, Object> user = jdbcTemplate.queryForMap(
                    "SELECT email, password_hash FROM users WHERE id = ?::uuid", userId);
            assertThat(user.get("email")).isEqualTo(email);
            assertThat((String) user.get("password_hash")).startsWith("$2").isNotEqualTo("senhaForte1");

            // ADR-002: o banco guarda o hash do refresh token, não o token.
            String refreshToken = result.getResponse().getCookie(RefreshTokenCookie.NAME).getValue();
            String storedHash = jdbcTemplate.queryForObject(
                    "SELECT token_hash FROM refresh_tokens WHERE user_id = ?::uuid", String.class, userId);
            assertThat(storedHash).isEqualTo(sha256(refreshToken)).isNotEqualTo(refreshToken);
        }

        @Test
        void recusaEmailJaCadastradoMesmoComMaiusculas() throws Exception {
            String email = uniqueEmail();
            register("Ana", email, "senhaForte1", "CLIENT").andExpect(status().isCreated());

            register("Outra Ana", email.toUpperCase(), "senhaForte1", "CLIENT")
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.detail").value("E-mail já cadastrado."));
        }

        @ParameterizedTest
        @ValueSource(strings = {"curta1", "somenteletras", "12345678"})
        void recusaSenhaForaDaRegra(String password) throws Exception {
            register("Ana", uniqueEmail(), password, "CLIENT")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].field").value("password"))
                    .andExpect(jsonPath("$.errors[0].message", not(emptyString())));
        }

        @Test
        void indicaTodosOsCamposInvalidos() throws Exception {
            mockMvc.perform(post(REGISTER_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"name": " ", "email": "nao-e-email", "password": "senhaForte1"}
                                    """))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Dados inválidos"))
                    .andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("name", "email", "role")));
        }

        @Test
        void recusaTipoDeContaInexistente() throws Exception {
            register("Ana", uniqueEmail(), "senhaForte1", "ADMIN")
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    class AccessToken {

        @Test
        void rotaProtegidaExigeToken() throws Exception {
            mockMvc.perform(get("/api/rota-protegida"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void tokenEmitidoNoCadastroEhAceito() throws Exception {
            String body = register("Ana", uniqueEmail(), "senhaForte1", "CLIENT")
                    .andReturn().getResponse().getContentAsString();
            String accessToken = JsonPath.read(body, "$.accessToken");

            // Passa pela autenticação; como a rota não existe, a resposta é 404 e não 401.
            mockMvc.perform(get("/api/rota-inexistente").header("Authorization", "Bearer " + accessToken))
                    .andExpect(status().isNotFound());
        }

        @Test
        void tokenAdulteradoEhRecusado() throws Exception {
            String body = register("Ana", uniqueEmail(), "senhaForte1", "CLIENT")
                    .andReturn().getResponse().getContentAsString();
            String accessToken = JsonPath.read(body, "$.accessToken");
            String tampered = accessToken.substring(0, accessToken.length() - 2) + "xx";

            mockMvc.perform(get("/api/rota-inexistente").header("Authorization", "Bearer " + tampered))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Nested
    class Login {

        @Test
        void entraComCredenciaisValidas() throws Exception {
            String email = uniqueEmail();
            registerUser(email);

            login(email.toUpperCase(), PASSWORD)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.accessToken", not(emptyString())))
                    .andExpect(jsonPath("$.user.email").value(email))
                    .andExpect(cookie().httpOnly(RefreshTokenCookie.NAME, true));
        }

        @Test
        void senhaErradaRecebeErroGenerico() throws Exception {
            String email = uniqueEmail();
            registerUser(email);

            login(email, "senhaErrada9")
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("E-mail ou senha inválidos."));
        }

        @Test
        void emailInexistenteRecebeOMesmoErro() throws Exception {
            login(uniqueEmail(), PASSWORD)
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("E-mail ou senha inválidos."));
        }

        @Test
        void bloqueiaASextaTentativaAposCincoErros() throws Exception {
            String email = uniqueEmail();
            registerUser(email);

            for (int i = 0; i < 5; i++) {
                login(email, "senhaErrada9").andExpect(status().isUnauthorized());
            }

            // Bloqueada mesmo com a senha certa (RNF04).
            login(email, PASSWORD)
                    .andExpect(status().isTooManyRequests())
                    .andExpect(header().exists("Retry-After"))
                    .andExpect(jsonPath("$.detail", containsString("Muitas tentativas")));
        }

        @Test
        void loginCorretoZeraOContador() throws Exception {
            String email = uniqueEmail();
            registerUser(email);

            for (int i = 0; i < 4; i++) {
                login(email, "senhaErrada9").andExpect(status().isUnauthorized());
            }
            login(email, PASSWORD).andExpect(status().isOk());
            for (int i = 0; i < 4; i++) {
                login(email, "senhaErrada9").andExpect(status().isUnauthorized());
            }
            login(email, PASSWORD).andExpect(status().isOk());
        }
    }

    @Nested
    class Refresh {

        @Test
        void renovaASessaoETrocaORefreshToken() throws Exception {
            String oldToken = refreshCookie(registerUser(uniqueEmail()));

            MvcResult result = refresh(oldToken)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.accessToken", not(emptyString())))
                    .andExpect(cookie().httpOnly(RefreshTokenCookie.NAME, true))
                    .andReturn();

            assertThat(refreshCookie(result)).isNotEqualTo(oldToken);
        }

        @Test
        void semCookieRecebe401() throws Exception {
            mockMvc.perform(post("/api/auth/refresh"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        void tokenDesconhecidoRecebe401() throws Exception {
            refresh("token-que-nao-existe").andExpect(status().isUnauthorized());
        }

        @Test
        void tokenExpiradoRecebe401() throws Exception {
            String token = refreshCookie(registerUser(uniqueEmail()));
            jdbcTemplate.update(
                    "UPDATE refresh_tokens SET expires_at = now() - interval '1 minute' WHERE token_hash = ?",
                    sha256(token));

            refresh(token).andExpect(status().isUnauthorized());
        }

        @Test
        void reusoDeTokenRevogadoEncerraTodasAsSessoes() throws Exception {
            String email = uniqueEmail();
            String sessionA = refreshCookie(registerUser(email));
            String sessionB = refreshCookie(login(email, PASSWORD).andReturn());

            String sessionA2 = refreshCookie(refresh(sessionA).andExpect(status().isOk()).andReturn());

            // Alguém reapresenta o token antigo da sessão A: indício de roubo (ADR-002).
            refresh(sessionA).andExpect(status().isUnauthorized());

            // Todas as sessões do usuário foram encerradas, inclusive a legítima.
            refresh(sessionA2).andExpect(status().isUnauthorized());
            refresh(sessionB).andExpect(status().isUnauthorized());
        }
    }

    @Nested
    class Logout {

        @Test
        void invalidaORefreshTokenEApagaOCookie() throws Exception {
            String token = refreshCookie(registerUser(uniqueEmail()));

            mockMvc.perform(post("/api/auth/logout").cookie(new Cookie(RefreshTokenCookie.NAME, token)))
                    .andExpect(status().isNoContent())
                    .andExpect(cookie().maxAge(RefreshTokenCookie.NAME, 0));

            refresh(token).andExpect(status().isUnauthorized());
        }

        @Test
        void semSessaoTambemResponde204() throws Exception {
            mockMvc.perform(post("/api/auth/logout"))
                    .andExpect(status().isNoContent());
        }
    }

    private static final String PASSWORD = "senhaForte1";

    private MvcResult registerUser(String email) throws Exception {
        return register("Usuário Teste", email, PASSWORD, "CLIENT")
                .andExpect(status().isCreated())
                .andReturn();
    }

    private ResultActions login(String email, String password) throws Exception {
        return mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email": "%s", "password": "%s"}
                        """.formatted(email, password)));
    }

    private ResultActions refresh(String refreshToken) throws Exception {
        return mockMvc.perform(post("/api/auth/refresh")
                .cookie(new Cookie(RefreshTokenCookie.NAME, refreshToken)));
    }

    private static String refreshCookie(MvcResult result) {
        Cookie cookie = result.getResponse().getCookie(RefreshTokenCookie.NAME);
        assertThat(cookie).as("cookie do refresh token").isNotNull();
        return cookie.getValue();
    }

    private ResultActions register(String name, String email, String password, String role) throws Exception {
        return mockMvc.perform(post(REGISTER_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "%s", "email": "%s", "password": "%s", "role": "%s"}
                        """.formatted(name, email, password, role)));
    }

    /** Cada teste usa um e-mail novo, então não é preciso limpar o banco entre eles. */
    private static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@teste.com";
    }

    private static String sha256(String value) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest);
    }
}
