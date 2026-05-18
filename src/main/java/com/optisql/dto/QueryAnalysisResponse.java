package com.optisql.dto;

import com.optisql.ai.dto.ExecutionInsights;
import com.optisql.ai.dto.ValidationStatus;
import com.optisql.analyzer.benchmark.dto.BenchmarkResult;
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
public class QueryAnalysisResponse {

    private String originalQuery;
    private List<QueryIssue> issues;
    private String optimizedQuery;
    private int score;

    private String aiOptimizedQuery;
    private String optimizationExplanation;
    private List<String> recommendedIndexes;
    private ExecutionInsights executionInsights;
    private ValidationStatus validationStatus;
    private BenchmarkResult benchmarkResult;
}
