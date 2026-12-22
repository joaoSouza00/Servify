package com.servify.auth.password;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "servify.mail")
public record MailProperties(String brevoApiKey, String from) {
}
