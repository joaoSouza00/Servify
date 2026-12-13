package com.servify.storage;

import java.nio.file.Path;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class StorageConfig implements WebMvcConfigurer {

    private final StorageProperties properties;

    public StorageConfig(StorageProperties properties) {
        this.properties = properties;
    }

    @Bean
    ImageStorage imageStorage() {
        if (StringUtils.hasText(properties.cloudinaryUrl())) {
            return new CloudinaryImageStorage(properties.cloudinaryUrl());
        }
        return new LocalImageStorage(localDir());
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        if (!StringUtils.hasText(properties.cloudinaryUrl())) {
            String location = localDir().toUri().toString();
            registry.addResourceHandler(LocalImageStorage.URL_PREFIX + "**")
                    .addResourceLocations(location.endsWith("/") ? location : location + "/");
        }
    }

    private Path localDir() {
        return Path.of(properties.localDir()).toAbsolutePath().normalize();
    }
}
