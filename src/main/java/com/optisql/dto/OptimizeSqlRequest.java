package com.optisql.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OptimizeSqlRequest(
        @NotBlank @Size(max = 500_000) String sql,
        String dialect
) {
}
