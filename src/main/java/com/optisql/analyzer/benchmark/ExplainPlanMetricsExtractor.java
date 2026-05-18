package com.optisql.analyzer.benchmark;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.optisql.analyzer.benchmark.dto.QueryPerformanceMetrics;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ExplainPlanMetricsExtractor {

    private static final Logger log = LoggerFactory.getLogger(ExplainPlanMetricsExtractor.class);

    private final ObjectMapper objectMapper;

    public ExplainPlanMetricsExtractor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public QueryPerformanceMetrics extract(String executionPlanJson) {
        if (executionPlanJson == null || executionPlanJson.isBlank()) {
            return unavailable("Execution plan JSON is empty");
        }

        try {
            JsonNode root = objectMapper.readTree(executionPlanJson);
            JsonNode planRoot = root.isArray() && !root.isEmpty() ? root.get(0) : root;
            JsonNode plan = planRoot.path("Plan");
            if (plan.isMissingNode()) {
                plan = planRoot;
            }

            Set<String> scanTypes = new LinkedHashSet<>();
            collectScanTypes(plan, scanTypes);
            long rowsScanned = sumActualRows(plan);

            Double totalCost = readDouble(planRoot, "Total Cost");
            if (totalCost == null) {
                totalCost = readDouble(plan, "Total Cost");
            }
            Double planningMs = readDouble(planRoot, "Planning Time");
            Double executionMs = readDouble(planRoot, "Execution Time");

            return QueryPerformanceMetrics.builder()
                    .planCaptured(true)
                    .timedOut(false)
                    .executionTimeMs(executionMs)
                    .totalCost(totalCost)
                    .rowsScanned(rowsScanned)
                    .scanTypes(List.copyOf(scanTypes))
                    .planningTimeMs(planningMs)
                    .build();
        } catch (Exception e) {
            log.warn("Failed to extract benchmark metrics from plan JSON: {}", e.getMessage());
            return QueryPerformanceMetrics.builder()
                    .planCaptured(false)
                    .errorMessage("Failed to parse execution plan: " + e.getMessage())
                    .scanTypes(List.of())
                    .build();
        }
    }

    private static void collectScanTypes(JsonNode node, Set<String> scanTypes) {
        if (node == null || node.isMissingNode()) {
            return;
        }
        String nodeType = node.path("Node Type").asText("");
        if (!nodeType.isBlank() && (nodeType.toLowerCase().contains("scan") || nodeType.toLowerCase().contains("join"))) {
            scanTypes.add(nodeType);
        }
        JsonNode plans = node.path("Plans");
        if (plans.isArray()) {
            for (JsonNode child : plans) {
                collectScanTypes(child, scanTypes);
            }
        }
    }

    private static long sumActualRows(JsonNode node) {
        if (node == null || node.isMissingNode()) {
            return 0L;
        }
        long total = 0L;
        String nodeType = node.path("Node Type").asText("");
        if (nodeType.toLowerCase().contains("scan")) {
            total += node.path("Actual Rows").asLong(0L);
        }
        JsonNode plans = node.path("Plans");
        if (plans.isArray()) {
            for (JsonNode child : plans) {
                total += sumActualRows(child);
            }
        }
        return total;
    }

    private static QueryPerformanceMetrics unavailable(String message) {
        return QueryPerformanceMetrics.builder()
                .planCaptured(false)
                .errorMessage(message)
                .scanTypes(List.of())
                .build();
    }

    private static Double readDouble(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (value.isMissingNode() || value.isNull()) {
            return null;
        }
        if (value.isNumber()) {
            return value.asDouble();
        }
        try {
            return Double.parseDouble(value.asText().replaceAll("[^0-9.\\-]", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
