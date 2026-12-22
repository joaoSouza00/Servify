package com.servify.shared.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String BEARER = "bearer";

    @Bean
    OpenAPI servifyOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Servify API")
                        .version("1.0")
                        .description("""
                                API do Servify: perfis de prestadores, publicações, avaliações e busca.
                                Para chamar as rotas protegidas, faça login em `POST /api/auth/login`
                                e informe o `accessToken` em **Authorize**."""))
                .components(new Components().addSecuritySchemes(BEARER, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER));
    }
}
