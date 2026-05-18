package com.optisql.ai.service.ollama;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.optisql.ai.dto.LlmStructuredOptimization;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses structured optimization JSON from LLM output. Models often emit comments, trailing commas,
 * or markdown fences — this parser tolerates common deviations before falling back to field extraction.
 */
final class LlmJsonResponseParser {

    private static final Pattern OPTIMIZED_QUERY_FIELD =
            Pattern.compile("\"optimizedQuery\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"", Pattern.DOTALL);
    private static final Pattern EXPLANATION_FIELD =
            Pattern.compile("\"optimizationExplanation\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"", Pattern.DOTALL);

    private final ObjectMapper lenientMapper;

    LlmJsonResponseParser(ObjectMapper baseMapper) {
        this.lenientMapper = JsonMapper.builder(baseMapper.getFactory())
                .enable(JsonParser.Feature.ALLOW_COMMENTS)
                .enable(JsonReadFeature.ALLOW_TRAILING_COMMA)
                .enable(JsonReadFeature.ALLOW_SINGLE_QUOTES)
                .enable(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS)
                .build();
    }

    LlmStructuredOptimization parse(String rawContent) throws Exception {
        String json = OllamaLlmOptimizationClient.extractJson(rawContent);
        try {
            return lenientMapper.readValue(json, LlmStructuredOptimization.class);
        } catch (Exception first) {
            try {
                return mapFromNode(lenientMapper.readTree(json));
            } catch (Exception second) {
                LlmStructuredOptimization fallback = extractWithRegex(json);
                if (fallback != null) {
                    return fallback;
                }
                first.addSuppressed(second);
                throw first;
            }
        }
    }

    private static LlmStructuredOptimization mapFromNode(JsonNode root) {
        if (root == null || !root.isObject()) {
            throw new IllegalArgumentException("Expected JSON object");
        }
        String optimizedQuery = flexibleText(root.get("optimizedQuery"));
        if (optimizedQuery == null || optimizedQuery.isBlank()) {
            throw new IllegalArgumentException("Missing optimizedQuery");
        }
        return new LlmStructuredOptimization(
                optimizedQuery,
                flexibleText(root.get("optimizationExplanation")),
                readStringList(root.get("recommendedIndexes")),
                flexibleText(root.get("estimatedPerformanceGain")),
                readStringList(root.get("warnings")));
    }

    private static LlmStructuredOptimization extractWithRegex(String json) {
        Matcher queryMatcher = OPTIMIZED_QUERY_FIELD.matcher(json);
        if (!queryMatcher.find()) {
            return null;
        }
        String optimizedQuery = unescapeJsonString(queryMatcher.group(1));
        if (optimizedQuery.isBlank()) {
            return null;
        }
        String explanation = null;
        Matcher explanationMatcher = EXPLANATION_FIELD.matcher(json);
        if (explanationMatcher.find()) {
            explanation = unescapeJsonString(explanationMatcher.group(1));
        }
        return new LlmStructuredOptimization(optimizedQuery, explanation, List.of(), null, List.of());
    }

    /**
     * Models sometimes return a string field as an object, e.g. {@code {"_raw_sql": "SELECT ..."}} instead of a
     * JSON string. Accept common shapes so we can still extract the SQL / explanation text.
     */
    private static String flexibleText(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }
        if (node.isTextual()) {
            String t = node.asText();
            return t.isBlank() ? null : t;
        }
        if (node.isObject()) {
            for (String key : List.of("_raw_sql", "raw_sql", "sql", "query", "optimizedQuery", "value", "text")) {
                JsonNode child = node.get(key);
                if (child != null && child.isTextual()) {
                    String t = child.asText();
                    if (!t.isBlank()) {
                        return t;
                    }
                }
            }
        }
        return null;
    }

    private static List<String> readStringList(JsonNode node) {
        if (node == null || !node.isArray()) {
            return List.of();
        }
        List<String> values = new ArrayList<>();
        node.forEach(element -> {
            if (element.isTextual()) {
                values.add(element.asText());
            }
        });
        return values;
    }

    private static String unescapeJsonString(String value) {
        return value
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t");
    }
}
