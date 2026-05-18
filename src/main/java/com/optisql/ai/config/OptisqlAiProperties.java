package com.optisql.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "optisql.ai")
public record OptisqlAiProperties(
        boolean enabled,
        boolean fallbackOnFailure,
        String provider,
        int maxPromptChars,
        int requestTimeoutSeconds,
        int connectTimeoutSeconds,
        int healthCheckCacheSeconds) {

    public OptisqlAiProperties {
        if (maxPromptChars <= 0) {
            maxPromptChars = 80_000;
        }
        if (requestTimeoutSeconds <= 0) {
            requestTimeoutSeconds = 45;
        }
        if (connectTimeoutSeconds <= 0) {
            connectTimeoutSeconds = 3;
        }
        if (healthCheckCacheSeconds <= 0) {
            healthCheckCacheSeconds = 10;
        }
        if (provider == null || provider.isBlank()) {
            provider = "ollama";
        }
    }

    public OptisqlAiProperties() {
        this(true, true, "ollama", 80_000, 45, 3, 10);
    }
}
