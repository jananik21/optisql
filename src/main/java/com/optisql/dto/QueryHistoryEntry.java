package com.optisql.dto;

import java.time.Instant;
import java.util.UUID;

public record QueryHistoryEntry(
        UUID id,
        String originalQuery,
        String optimizedQuery,
        Integer score,
        Instant createdAt) {}
