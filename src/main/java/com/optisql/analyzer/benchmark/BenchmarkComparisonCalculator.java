package com.optisql.analyzer.benchmark;

import com.optisql.analyzer.benchmark.dto.BenchmarkResult;
import com.optisql.analyzer.benchmark.dto.QueryPerformanceMetrics;
import org.springframework.stereotype.Component;

@Component
public class BenchmarkComparisonCalculator {

    public BenchmarkResult compare(QueryPerformanceMetrics original, QueryPerformanceMetrics optimized) {
        boolean originalOk = original != null && original.isPlanCaptured();
        boolean optimizedOk = optimized != null && optimized.isPlanCaptured();

        if (!originalOk && !optimizedOk) {
            return BenchmarkResult.builder()
                    .available(false)
                    .original(original)
                    .optimized(optimized)
                    .summary(buildUnavailableSummary(original, optimized))
                    .build();
        }

        Double performanceImprovement = computeImprovementPercent(
                original != null ? original.getExecutionTimeMs() : null,
                optimized != null ? optimized.getExecutionTimeMs() : null);

        Double costReduction = computeImprovementPercent(
                original != null ? original.getTotalCost() : null,
                optimized != null ? optimized.getTotalCost() : null);

        return BenchmarkResult.builder()
                .available(originalOk && optimizedOk)
                .original(original)
                .optimized(optimized)
                .performanceImprovementPercent(performanceImprovement)
                .costReductionPercent(costReduction)
                .summary(buildSummary(original, optimized, performanceImprovement, costReduction))
                .build();
    }

    static Double computeImprovementPercent(Double baseline, Double improved) {
        if (baseline == null || improved == null || baseline <= 0) {
            return null;
        }
        return ((baseline - improved) / baseline) * 100.0;
    }

    private static String buildUnavailableSummary(
            QueryPerformanceMetrics original, QueryPerformanceMetrics optimized) {
        String originalMsg = messageFor(original);
        String optimizedMsg = messageFor(optimized);
        if (originalMsg.equals(optimizedMsg)) {
            return originalMsg;
        }
        return "Original: " + originalMsg + "; Optimized: " + optimizedMsg;
    }

    private static String buildSummary(
            QueryPerformanceMetrics original,
            QueryPerformanceMetrics optimized,
            Double performanceImprovement,
            Double costReduction) {
        if (original == null || optimized == null) {
            return "Benchmark incomplete";
        }
        if (original.isTimedOut() || optimized.isTimedOut()) {
            return "Benchmark incomplete due to query timeout";
        }
        if (!original.isPlanCaptured() || !optimized.isPlanCaptured()) {
            return buildUnavailableSummary(original, optimized);
        }

        StringBuilder summary = new StringBuilder("Benchmark completed");
        if (performanceImprovement != null) {
            summary.append(String.format("; execution time %+.1f%%", performanceImprovement));
        }
        if (costReduction != null) {
            summary.append(String.format("; planner cost %+.1f%%", costReduction));
        }
        return summary.toString();
    }

    private static String messageFor(QueryPerformanceMetrics metrics) {
        if (metrics == null) {
            return "metrics unavailable";
        }
        if (metrics.isTimedOut()) {
            return "query timed out";
        }
        if (metrics.getErrorMessage() != null && !metrics.getErrorMessage().isBlank()) {
            return metrics.getErrorMessage();
        }
        if (!metrics.isPlanCaptured()) {
            return "plan not captured";
        }
        return "ok";
    }
}
