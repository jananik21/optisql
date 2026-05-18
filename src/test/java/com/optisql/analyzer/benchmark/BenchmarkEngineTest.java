package com.optisql.analyzer.benchmark;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.optisql.analyzer.benchmark.config.OptisqlBenchmarkProperties;
import com.optisql.analyzer.benchmark.dto.BenchmarkResult;
import com.optisql.analyzer.benchmark.dto.QueryPerformanceMetrics;
import com.optisql.exception.ExecutionPlanException;
import com.optisql.exception.UnsafeSqlQueryException;
import com.optisql.plan.ExecutionPlanDialect;
import com.optisql.plan.ExecutionPlanService;
import com.optisql.validator.QuerySafetyValidator;
import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BenchmarkEngineTest {

    @Mock
    private QuerySafetyValidator querySafetyValidator;

    @Mock
    private ExecutionPlanService executionPlanService;

    @Mock
    private ExplainPlanMetricsExtractor metricsExtractor;

    private BenchmarkEngine benchmarkEngine;

    @BeforeEach
    void setUp() {
        benchmarkEngine = new BenchmarkEngine(
                new OptisqlBenchmarkProperties(true),
                querySafetyValidator,
                executionPlanService,
                metricsExtractor,
                new BenchmarkComparisonCalculator());
    }

    @Test
    void compare_rejectsUnsafeQuery() {
        org.mockito.Mockito.doThrow(new UnsafeSqlQueryException("blocked"))
                .when(querySafetyValidator)
                .validate("DELETE FROM users");

        assertThatThrownBy(() -> benchmarkEngine.compare("DELETE FROM users", "SELECT 1"))
                .isInstanceOf(UnsafeSqlQueryException.class);
    }

    @Test
    void compare_returnsUnavailableWhenExplainNotConfigured() {
        when(executionPlanService.getDefaultDialect()).thenReturn(ExecutionPlanDialect.POSTGRESQL);
        when(executionPlanService.isSupported(ExecutionPlanDialect.POSTGRESQL)).thenReturn(false);

        BenchmarkResult result = benchmarkEngine.compare("SELECT 1", "SELECT 1");

        assertThat(result.isAvailable()).isFalse();
        assertThat(result.getSummary()).contains("not configured");
    }

    @Test
    void compare_capturesTimeoutWithoutThrowing() {
        when(executionPlanService.getDefaultDialect()).thenReturn(ExecutionPlanDialect.POSTGRESQL);
        when(executionPlanService.isSupported(ExecutionPlanDialect.POSTGRESQL)).thenReturn(true);
        when(executionPlanService.explainAnalyzeJson(anyString()))
                .thenThrow(new ExecutionPlanException("Execution plan query timed out after 30 seconds"));

        BenchmarkResult result = benchmarkEngine.compare("SELECT 1", "SELECT 2");

        assertThat(result.isAvailable()).isFalse();
        assertThat(result.getOriginal().isTimedOut()).isTrue();
        verify(querySafetyValidator).validate("SELECT 1");
        verify(querySafetyValidator).validate("SELECT 2");
    }

    @Test
    void compare_handlesUndefinedRelationWithoutTreatingAsTimeout() {
        when(executionPlanService.getDefaultDialect()).thenReturn(ExecutionPlanDialect.POSTGRESQL);
        when(executionPlanService.isSupported(ExecutionPlanDialect.POSTGRESQL)).thenReturn(true);
        SQLException sql = new SQLException("relation \"uam_population_report\" does not exist", "42P01");
        when(executionPlanService.explainAnalyzeJson(anyString()))
                .thenThrow(
                        new ExecutionPlanException(
                                "The query references a table or view that is not present in the configured explain "
                                        + "PostgreSQL database.",
                                sql));

        BenchmarkResult result = benchmarkEngine.compare("SELECT 1 FROM uam_population_report", "SELECT 1");

        assertThat(result.isAvailable()).isFalse();
        assertThat(result.getOriginal().isTimedOut()).isFalse();
        assertThat(result.getSummary())
                .contains("not present in the configured explain PostgreSQL database");
    }
}
