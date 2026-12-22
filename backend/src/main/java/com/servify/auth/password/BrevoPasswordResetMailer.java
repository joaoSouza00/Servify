package com.servify.auth.password;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.HtmlUtils;

class BrevoPasswordResetMailer implements PasswordResetMailer {

    private static final Logger log = LoggerFactory.getLogger(BrevoPasswordResetMailer.class);
    private static final String SUBJECT = "Redefinição de senha do Servify";

    private final RestClient restClient;
    private final String from;

    BrevoPasswordResetMailer(MailProperties properties) {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.brevo.com/v3")
                .defaultHeader("api-key", properties.brevoApiKey())
                .build();
        this.from = properties.from();
    }

    @Override
    public void sendResetLink(String email, String name, String link) {
        try {
            send(email, name, link);
        } catch (RestClientException e) {
            // A resposta da API continua a mesma: um erro aqui revelaria que o e-mail tem conta.
            log.error("Falha ao enviar o e-mail de redefinição de senha.", e);
        }
    }

    private void send(String email, String name, String link) {
        restClient.post()
                .uri("/smtp/email")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "sender", Map.of("name", "Servify", "email", from),
                        "to", List.of(Map.of("email", email, "name", name)),
                        "subject", SUBJECT,
                        "htmlContent", html(name, link)))
                .retrieve()
                .toBodilessEntity();
    }

    private static String html(String name, String link) {
        String safeLink = HtmlUtils.htmlEscape(link);
        return """
                <p>Olá, %s!</p>
                <p>Recebemos um pedido para redefinir a senha da sua conta no Servify.</p>
                <p><a href="%s">Criar uma nova senha</a></p>
                <p>O link vale por 30 minutos e só pode ser usado uma vez.
                Se você não pediu, ignore este e-mail: sua senha continua a mesma.</p>
                """.formatted(HtmlUtils.htmlEscape(name), safeLink);
    }
}
