package com.optisql.ai.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * JSON schema expected from the LLM. Mapped internally before building {@link AIOptimizationResponse}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LlmStructuredOptimization(
        String optimizedQuery,
        String optimizationExplanation,
        List<String> recommendedIndexes,
        String estimatedPerformanceGain,
        List<String> warnings) {}
