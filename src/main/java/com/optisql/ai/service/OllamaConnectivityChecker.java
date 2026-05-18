package com.optisql.ai.service;

import com.optisql.ai.config.OptisqlAiProperties;
import java.net.HttpURLConnection;
import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Lightweight reachability probe so analysis can skip AI when Ollama is down instead of blocking
 * on a long-running chat request.
 */
@Component
@ConditionalOnProperty(prefix = "optisql.ai", name = "enabled", havingValue = "true")
public class OllamaConnectivityChecker {

    private static final Logger log = LoggerFactory.getLogger(OllamaConnectivityChecker.class);

    private final String healthUrl;
    private final int connectTimeoutMs;
    private final int readTimeoutMs;
    private final long cacheTtlMs;

    private volatile boolean lastReachable;
    private volatile long lastCheckedAtMs;

    public OllamaConnectivityChecker(
            OptisqlAiProperties aiProperties,
            @Value("${spring.ai.ollama.base-url:http://localhost:11434}") String baseUrl) {
        String normalized = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.healthUrl = normalized + "/api/tags";
        this.connectTimeoutMs = aiProperties.connectTimeoutSeconds() * 1000;
        this.readTimeoutMs = aiProperties.connectTimeoutSeconds() * 1000;
        this.cacheTtlMs = aiProperties.healthCheckCacheSeconds() * 1000L;
        this.lastReachable = false;
        this.lastCheckedAtMs = 0L;
    }

    public boolean isReachable() {
        long now = System.currentTimeMillis();
        if (now - lastCheckedAtMs < cacheTtlMs) {
            return lastReachable;
        }
        lastReachable = probe();
        lastCheckedAtMs = now;
        return lastReachable;
    }

    private boolean probe() {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create(healthUrl).toURL().openConnection();
            connection.setConnectTimeout(connectTimeoutMs);
            connection.setReadTimeout(readTimeoutMs);
            connection.setRequestMethod("GET");
            int status = connection.getResponseCode();
            boolean ok = status >= 200 && status < 300;
            if (!ok) {
                log.debug("Ollama health check returned HTTP {}", status);
            }
            return ok;
        } catch (Exception e) {
            log.debug("Ollama unreachable at {}: {}", healthUrl, e.getMessage());
            return false;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
