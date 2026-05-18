package com.optisql.analyzer.benchmark.dto;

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
public class QueryPerformanceMetrics {

    private boolean planCaptured;
    private boolean timedOut;
    private String errorMessage;
    private Double executionTimeMs;
    private Double totalCost;
    private Long rowsScanned;
    private List<String> scanTypes;
    private Double planningTimeMs;
}
