package com.optisql.analyzer.benchmark;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.optisql.analyzer.benchmark.dto.QueryPerformanceMetrics;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.util.StreamUtils;

class ExplainPlanMetricsExtractorTest {

    private ExplainPlanMetricsExtractor extractor;

    @BeforeEach
    void setUp() {
        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        extractor = new ExplainPlanMetricsExtractor(mapper);
    }

    @Test
    void extract_parsesExecutionTimeCostRowsAndScans() throws Exception {
        String json = StreamUtils.copyToString(
                getClass().getResourceAsStream("/benchmark/sample-explain-plan.json"), StandardCharsets.UTF_8);

        QueryPerformanceMetrics metrics = extractor.extract(json);

        assertThat(metrics.isPlanCaptured()).isTrue();
        assertThat(metrics.getExecutionTimeMs()).isEqualTo(15.75);
        assertThat(metrics.getPlanningTimeMs()).isEqualTo(0.42);
        assertThat(metrics.getTotalCost()).isEqualTo(180.5);
        assertThat(metrics.getRowsScanned()).isEqualTo(1250L);
        assertThat(metrics.getScanTypes()).contains("Seq Scan", "Hash Join", "Index Scan");
    }

    @Test
    void extract_returnsUnavailableForBlankInput() {
        QueryPerformanceMetrics metrics = extractor.extract("  ");

        assertThat(metrics.isPlanCaptured()).isFalse();
        assertThat(metrics.getErrorMessage()).contains("empty");
    }
}
