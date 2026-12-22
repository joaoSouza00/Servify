package com.servify.auth.password;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class MailConfig {

    @Bean
    PasswordResetMailer passwordResetMailer(MailProperties properties) {
        if (properties.brevoApiKey() == null || properties.brevoApiKey().isBlank()) {
            return new LogPasswordResetMailer();
        }
        if (properties.from() == null || properties.from().isBlank()) {
            throw new IllegalStateException("MAIL_FROM é obrigatório quando BREVO_API_KEY está configurada.");
        }
        return new BrevoPasswordResetMailer(properties);
    }
}
