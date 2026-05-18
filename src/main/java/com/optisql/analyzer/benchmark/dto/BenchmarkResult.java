package com.optisql.analyzer.benchmark.dto;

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
public class BenchmarkResult {

    private boolean available;
    private String summary;
    private QueryPerformanceMetrics original;
    private QueryPerformanceMetrics optimized;
    private Double performanceImprovementPercent;
    private Double costReductionPercent;
}
