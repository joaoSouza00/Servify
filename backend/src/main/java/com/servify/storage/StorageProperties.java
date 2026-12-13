package com.servify.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "servify.storage")
public record StorageProperties(String cloudinaryUrl, String localDir) {
}
