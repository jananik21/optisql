package com.optisql.analyzer.benchmark;

import com.optisql.analyzer.benchmark.config.OptisqlBenchmarkProperties;
import com.optisql.analyzer.benchmark.dto.BenchmarkResult;
import com.optisql.analyzer.benchmark.dto.QueryPerformanceMetrics;
import com.optisql.exception.ExecutionPlanException;
import com.optisql.plan.ExecutionPlanService;
import com.optisql.validator.QuerySafetyValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class BenchmarkEngine {

    private static final Logger log = LoggerFactory.getLogger(BenchmarkEngine.class);

    private final OptisqlBenchmarkProperties benchmarkProperties;
    private final QuerySafetyValidator querySafetyValidator;
    private final ExecutionPlanService executionPlanService;
    private final ExplainPlanMetricsExtractor metricsExtractor;
    private final BenchmarkComparisonCalculator comparisonCalculator;

    public BenchmarkEngine(
            OptisqlBenchmarkProperties benchmarkProperties,
            QuerySafetyValidator querySafetyValidator,
            ExecutionPlanService executionPlanService,
            ExplainPlanMetricsExtractor metricsExtractor,
            BenchmarkComparisonCalculator comparisonCalculator) {
        this.benchmarkProperties = benchmarkProperties;
        this.querySafetyValidator = querySafetyValidator;
        this.executionPlanService = executionPlanService;
        this.metricsExtractor = metricsExtractor;
        this.comparisonCalculator = comparisonCalculator;
    }

    /**
     * Compares original vs optimized SQL using PostgreSQL {@code EXPLAIN (ANALYZE, FORMAT JSON)}.
     * Unsafe queries are rejected; timeouts are captured per-query without failing the whole analysis.
     */
    public BenchmarkResult compare(String originalSql, String optimizedSql) {
        if (!benchmarkProperties.enabled()) {
            return unavailable("Query benchmarking is disabled in configuration");
        }

        querySafetyValidator.validate(originalSql);
        querySafetyValidator.validate(optimizedSql);

        if (!executionPlanService.isSupported(executionPlanService.getDefaultDialect())) {
            return unavailable(
                    "PostgreSQL EXPLAIN is not configured. Enable optisql.explain.postgresql.enabled");
        }

        log.info(
                "Running query benchmark originalLen={} optimizedLen={}",
                originalSql.length(),
                optimizedSql.length());

        QueryPerformanceMetrics original = captureMetrics(originalSql);
        QueryPerformanceMetrics optimized = captureMetrics(optimizedSql);

        return comparisonCalculator.compare(original, optimized);
    }

    private QueryPerformanceMetrics captureMetrics(String sql) {
        try {
            String planJson = executionPlanService.explainAnalyzeJson(sql);
            return metricsExtractor.extract(planJson);
        } catch (ExecutionPlanException e) {
            if (e.isUndefinedRelation()) {
                log.debug("Benchmark EXPLAIN skipped (relation missing in explain DB): {}", e.getMessage());
            } else {
                log.info("Benchmark EXPLAIN failed for query: {}", e.getMessage());
            }
            if (isTimeout(e)) {
                return QueryPerformanceMetrics.builder()
                        .planCaptured(false)
                        .timedOut(true)
                        .errorMessage(e.getMessage())
                        .scanTypes(java.util.List.of())
                        .build();
            }
            return QueryPerformanceMetrics.builder()
                    .planCaptured(false)
                    .errorMessage(e.getMessage())
                    .scanTypes(java.util.List.of())
                    .build();
        }
    }

    private static boolean isTimeout(ExecutionPlanException e) {
        String message = e.getMessage();
        return message != null && message.toLowerCase().contains("timed out");
    }

    private static BenchmarkResult unavailable(String message) {
        return BenchmarkResult.builder()
                .available(false)
                .summary(message)
                .build();
    }
}
