package com.servify.auth.password;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "servify.password-reset")
public record PasswordResetProperties(Duration ttl, String frontendUrl) {
}
