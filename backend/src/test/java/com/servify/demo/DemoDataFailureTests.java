package com.servify.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

import com.servify.IntegrationTest;
import com.servify.storage.ImageStorage;
import com.servify.storage.StoredImage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** O armazenamento falha no meio da carga; a API precisa subir e conseguir repetir a carga depois. */
@IntegrationTest
@TestPropertySource(properties = "servify.demo-data.enabled=true")
class DemoDataFailureTests {

    private static final String DEMO_USERS = "select count(*) from users where email like '%@servify.demo'";

    @Autowired
    private DemoDataSeeder seeder;

    @Autowired
    private JdbcTemplate jdbc;

    @MockitoBean
    private ImageStorage imageStorage;

    @Test
    void falhaNaoDerrubaAApiNemDeixaContasPelaMetade() {
        jdbc.execute("truncate users cascade");
        StoredImage stored = new StoredImage("https://imagens.test/foto.jpg", "foto");
        when(imageStorage.upload(any(), any(), any()))
                .thenReturn(stored, stored)
                .thenThrow(new IllegalStateException("fora do ar"));

        seeder.seed();
        assertThat(jdbc.queryForObject(DEMO_USERS, Integer.class)).isZero();

        reset(imageStorage);
        when(imageStorage.upload(any(), any(), any())).thenReturn(stored);
        seeder.seed();
        assertThat(jdbc.queryForObject(DEMO_USERS, Integer.class))
                .isEqualTo(DemoCatalog.PROVIDERS.size() + DemoCatalog.CLIENTS.size());
    }
}
