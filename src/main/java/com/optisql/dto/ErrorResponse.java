package com.optisql.dto;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(
        Instant timestamp,
        int status,
        String code,
        String error,
        String message,
        String path,
        List<String> details) {

    public ErrorResponse {
        if (details == null) {
            details = List.of();
        }
    }
}
