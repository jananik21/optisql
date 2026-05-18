package com.optisql.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "optisql")
public record OptisqlProperties(
        boolean aiEnabled,
        int maxSqlLengthChars
) {
    public OptisqlProperties {
        if (maxSqlLengthChars <= 0) {
            maxSqlLengthChars = 100_000;
        }
    }

    public OptisqlProperties() {
        this(false, 100_000);
    }
}
