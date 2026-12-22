package com.servify.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.servify.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
@TestPropertySource(properties = "servify.demo-data.enabled=true")
class DemoDataSeederTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private DemoDataSeeder seeder;

    @Test
    void prestadoresAparecemNoFeedENaBusca() throws Exception {
        mockMvc.perform(get("/api/feed").param("size", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].provider.professionalName", hasItem("Juliana Pinturas")));
        mockMvc.perform(get("/api/providers").param("q", "faxina"))
                .andExpect(jsonPath("$.content[*].professionalName", hasItem("Ana Paula Limpezas")));
    }

    @Test
    void mediaDasAvaliacoesERecalculada() throws Exception {
        String slug = jdbc.queryForObject(
                "select slug from provider_profiles where professional_name = 'Juliana Pinturas'", String.class);

        mockMvc.perform(get("/api/providers/" + slug))
                .andExpect(jsonPath("$.ratingCount").value((int) DemoCatalog.REVIEWS.stream()
                        .filter(r -> r.provider() == 0).count()));
    }

    @Test
    void contaDeDemonstracaoEntra() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"%s\", \"password\": \"%s\"}"
                                .formatted(DemoCatalog.CLIENT_EMAIL, DemoCatalog.PASSWORD)))
                .andExpect(status().isOk());
    }

    @Test
    void criaAsConversasDeExemplo() {
        assertThat(jdbc.queryForObject("select count(*) from conversations", Integer.class))
                .isEqualTo(DemoCatalog.CHATS.size());
        assertThat(jdbc.queryForObject("select count(*) from messages", Integer.class))
                .isEqualTo(DemoCatalog.CHATS.stream().mapToInt(chat -> chat.lines().size()).sum());
    }

    @Test
    void naoDuplicaQuandoRodaDeNovo() {
        Integer before = jdbc.queryForObject("select count(*) from users", Integer.class);

        seeder.seed();

        assertThat(jdbc.queryForObject("select count(*) from users", Integer.class)).isEqualTo(before);
    }
}
