package com.optisql.dto;

import java.util.List;
import java.util.UUID;

public record OptimizeSqlResponse(
        UUID jobId,
        String optimizedSql,
        List<String> suggestions,
        List<String> warnings
) {
}
