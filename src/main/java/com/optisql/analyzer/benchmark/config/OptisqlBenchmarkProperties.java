package com.optisql.analyzer.benchmark.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "optisql.benchmark")
public record OptisqlBenchmarkProperties(boolean enabled) {

    public OptisqlBenchmarkProperties {
        // default enabled when property omitted
    }

    public OptisqlBenchmarkProperties() {
        this(true);
    }
}
