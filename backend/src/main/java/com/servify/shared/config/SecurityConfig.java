package com.servify.shared.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Regras de segurança da API (ADR-002).
 * Stateless: sem sessão no servidor e sem CSRF; cada requisição traz o access token
 * no cabeçalho {@code Authorization: Bearer ...}.
 */
@Configuration
public class SecurityConfig {

    /** Custo do BCrypt definido na ADR-002 (RNF01 exige no mínimo 10). */
    private static final int BCRYPT_STRENGTH = 12;

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http, JwtAuthenticationConverter jwtAuthenticationConverter) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health", "/error").permitAll()
                        // Endpoints de sessão: não usam o access token (refresh e logout usam o cookie).
                        .requestMatchers(HttpMethod.POST,
                                "/api/auth/register", "/api/auth/login",
                                "/api/auth/refresh", "/api/auth/logout",
                                "/api/auth/password/forgot", "/api/auth/password/reset").permitAll()
                        // Vem antes da regra pública de /api/providers/**: precisa do usuário logado.
                        .requestMatchers(HttpMethod.GET, "/api/providers/*/reviews/mine").hasRole("CLIENT")
                        .requestMatchers(HttpMethod.GET,
                                "/api/categories", "/api/feed", "/api/feed/cities", "/api/posts/*", "/api/posts/*/like",
                                "/api/providers/**", "/uploads/**").permitAll()
                        // RN13: só clientes avaliam.
                        .requestMatchers(HttpMethod.POST, "/api/providers/*/reviews").hasRole("CLIENT")
                        .requestMatchers("/api/reviews/**").hasRole("CLIENT")
                        // RN24: só o cliente inicia uma conversa.
                        .requestMatchers(HttpMethod.POST, "/api/conversations").hasRole("CLIENT")
                        .requestMatchers(HttpMethod.POST, "/api/posts").hasRole("PROVIDER")
                        .requestMatchers(HttpMethod.PUT, "/api/posts/*").hasRole("PROVIDER")
                        .requestMatchers(HttpMethod.DELETE, "/api/posts/*").hasRole("PROVIDER")
                        .requestMatchers("/api/me/provider-profile/**", "/api/me/posts").hasRole("PROVIDER")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)))
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(BCRYPT_STRENGTH);
    }
}
