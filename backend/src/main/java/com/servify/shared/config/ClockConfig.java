package com.servify.shared.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

    /** Relógio injetável: permite testar expiração de tokens sem esperar o tempo passar. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
