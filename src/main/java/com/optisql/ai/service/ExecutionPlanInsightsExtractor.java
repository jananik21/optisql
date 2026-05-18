package com.optisql.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.optisql.ai.dto.ExecutionInsights;
import com.optisql.ai.dto.PlanUnavailableCode;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ExecutionPlanInsightsExtractor {

    private static final Logger log = LoggerFactory.getLogger(ExecutionPlanInsightsExtractor.class);

    private final ObjectMapper objectMapper;

    public ExecutionPlanInsightsExtractor(ObjectMapper aiObjectMapper) {
        this.objectMapper = aiObjectMapper;
    }

    public ExecutionInsights unavailable(PlanUnavailableCode code, String reason) {
        String message = reason != null && !reason.isBlank() ? reason : defaultMessage(code);
        return ExecutionInsights.builder()
                .planAvailable(false)
                .unavailableCode(code)
                .unavailableReason(message)
                .sequentialScans(List.of())
                .indexScans(List.of())
                .joinTypes(List.of())
                .summaryLines(List.of(message))
                .build();
    }

    private static String defaultMessage(PlanUnavailableCode code) {
        return switch (code) {
            case EXPLAIN_DISABLED -> "PostgreSQL EXPLAIN is not enabled on the engine";
            case MISSING_RELATION ->
                    "Referenced tables or views are not present in the configured explain PostgreSQL database";
            case TIMEOUT -> "Execution plan query timed out";
            case ERROR -> "Execution plan could not be obtained";
        };
    }

    public ExecutionInsights extract(String executionPlanJson) {
        if (executionPlanJson == null || executionPlanJson.isBlank()) {
            return unavailable(
                    PlanUnavailableCode.EXPLAIN_DISABLED,
                    "Execution plan not available. Enable optisql.explain.postgresql and point it at a database "
                            + "that contains the tables referenced in your query.");
        }

        try {
            JsonNode root = objectMapper.readTree(executionPlanJson);
            JsonNode planRoot = root.isArray() && root.size() > 0 ? root.get(0) : root;
            JsonNode plan = planRoot.path("Plan");
            if (plan.isMissingNode()) {
                plan = planRoot;
            }

            Set<String> seqScans = new LinkedHashSet<>();
            Set<String> indexScans = new LinkedHashSet<>();
            Set<String> joins = new LinkedHashSet<>();
            List<String> summaries = new ArrayList<>();

            walkPlan(plan, seqScans, indexScans, joins, summaries);

            Double totalCost = readDouble(planRoot, "Total Cost");
            if (totalCost == null) {
                totalCost = readDouble(plan, "Total Cost");
            }
            Double planningMs = readDouble(planRoot, "Planning Time");
            Double executionMs = readDouble(planRoot, "Execution Time");

            if (!seqScans.isEmpty()) {
                summaries.add("Sequential scans on: " + String.join(", ", seqScans));
            }

            return ExecutionInsights.builder()
                    .planAvailable(true)
                    .totalCost(totalCost)
                    .planningTimeMs(planningMs)
                    .executionTimeMs(executionMs)
                    .sequentialScans(List.copyOf(seqScans))
                    .indexScans(List.copyOf(indexScans))
                    .joinTypes(List.copyOf(joins))
                    .summaryLines(List.copyOf(summaries))
                    .rawPlanJson(executionPlanJson)
                    .build();
        } catch (Exception e) {
            log.warn("Failed to parse execution plan JSON: {}", e.getMessage());
            return ExecutionInsights.builder()
                    .planAvailable(false)
                    .rawPlanJson(executionPlanJson)
                    .summaryLines(List.of("Execution plan parse failed: " + e.getMessage()))
                    .sequentialScans(List.of())
                    .indexScans(List.of())
                    .joinTypes(List.of())
                    .build();
        }
    }

    private static void walkPlan(
            JsonNode node,
            Set<String> seqScans,
            Set<String> indexScans,
            Set<String> joins,
            List<String> summaries) {
        if (node == null || node.isMissingNode()) {
            return;
        }
        String nodeType = node.path("Node Type").asText("");
        String relation = node.path("Relation Name").asText("");
        if ("Seq Scan".equalsIgnoreCase(nodeType) && !relation.isBlank()) {
            seqScans.add(relation);
        }
        if (nodeType.toLowerCase().contains("index") && !relation.isBlank()) {
            indexScans.add(relation + " (" + nodeType + ")");
        }
        if (nodeType.toLowerCase().contains("join")) {
            joins.add(nodeType);
        }
        Double cost = readDouble(node, "Total Cost");
        if (cost != null && cost > 10_000 && !relation.isBlank()) {
            summaries.add("High cost node " + nodeType + " on " + relation + " cost=" + cost);
        }
        JsonNode plans = node.path("Plans");
        if (plans.isArray()) {
            for (JsonNode child : plans) {
                walkPlan(child, seqScans, indexScans, joins, summaries);
            }
        }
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
            return Double.parseDouble(value.asText().replaceAll("[^0-9.]", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
