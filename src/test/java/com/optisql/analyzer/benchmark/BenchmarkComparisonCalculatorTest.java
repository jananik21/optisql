package com.optisql.analyzer.benchmark;

import static org.assertj.core.api.Assertions.assertThat;

import com.optisql.analyzer.benchmark.dto.BenchmarkResult;
import com.optisql.analyzer.benchmark.dto.QueryPerformanceMetrics;
import java.util.List;
import org.junit.jupiter.api.Test;

class BenchmarkComparisonCalculatorTest {

    private final BenchmarkComparisonCalculator calculator = new BenchmarkComparisonCalculator();

    @Test
    void compare_calculatesImprovementPercentages() {
        QueryPerformanceMetrics original = QueryPerformanceMetrics.builder()
                .planCaptured(true)
                .executionTimeMs(100.0)
                .totalCost(200.0)
                .rowsScanned(10_000L)
                .scanTypes(List.of("Seq Scan"))
                .build();

        QueryPerformanceMetrics optimized = QueryPerformanceMetrics.builder()
                .planCaptured(true)
                .executionTimeMs(40.0)
                .totalCost(80.0)
                .rowsScanned(500L)
                .scanTypes(List.of("Index Scan"))
                .build();

        BenchmarkResult result = calculator.compare(original, optimized);

        assertThat(result.isAvailable()).isTrue();
        assertThat(result.getPerformanceImprovementPercent()).isEqualTo(60.0);
        assertThat(result.getCostReductionPercent()).isEqualTo(60.0);
        assertThat(result.getSummary()).contains("Benchmark completed");
    }

    @Test
    void computeImprovementPercent_returnsNullWhenBaselineMissing() {
        assertThat(BenchmarkComparisonCalculator.computeImprovementPercent(null, 10.0))
                .isNull();
        assertThat(BenchmarkComparisonCalculator.computeImprovementPercent(0.0, 10.0))
                .isNull();
    }
}
