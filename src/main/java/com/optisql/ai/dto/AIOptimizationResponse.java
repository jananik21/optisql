package com.optisql.ai.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIOptimizationResponse {

    private String optimizedQuery;
    private String optimizationExplanation;
    private List<String> recommendedIndexes;
    private String estimatedPerformanceGain;
    private List<String> warnings;
}
