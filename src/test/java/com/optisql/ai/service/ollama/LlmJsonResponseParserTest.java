package com.optisql.ai.service.ollama;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.optisql.ai.dto.LlmStructuredOptimization;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LlmJsonResponseParserTest {

    private LlmJsonResponseParser parser;

    @BeforeEach
    void setUp() {
        parser = new LlmJsonResponseParser(new ObjectMapper());
    }

    @Test
    void parsesJsonWithLineComments() throws Exception {
        String raw =
                """
                {
                  "optimizedQuery": "SELECT id FROM users WHERE active = true",
                  // replaced star with explicit columns
                  "optimizationExplanation": "Less I/O",
                  "recommendedIndexes": [],
                  "estimatedPerformanceGain": "Low",
                  "warnings": []
                }
                """;

        LlmStructuredOptimization result = parser.parse(raw);

        assertThat(result.optimizedQuery()).isEqualTo("SELECT id FROM users WHERE active = true");
        assertThat(result.optimizationExplanation()).isEqualTo("Less I/O");
    }

    @Test
    void extractsFromMarkdownFence() throws Exception {
        String raw =
                """
                ```json
                {
                  "optimizedQuery": "SELECT id FROM users",
                  "optimizationExplanation": "ok",
                  "recommendedIndexes": [],
                  "estimatedPerformanceGain": "n/a",
                  "warnings": []
                }
                ```
                """;

        LlmStructuredOptimization result = parser.parse(raw);

        assertThat(result.optimizedQuery()).isEqualTo("SELECT id FROM users");
    }

    @Test
    void fallsBackToRegexWhenJsonIsMalformed() throws Exception {
        String raw =
                """
                Here is the result:
                {
                  "optimizedQuery": "SELECT id, email FROM users WHERE active = true",
                  "optimizationExplanation": "explicit columns",
                  broken tail
                """;

        LlmStructuredOptimization result = parser.parse(raw);

        assertThat(result.optimizedQuery()).contains("SELECT id, email FROM users");
    }

    @Test
    void parsesOptimizedQueryAsObjectWithRawSql() throws Exception {
        String raw =
                """
                {
                  "optimizedQuery": {"_raw_sql": "SELECT id FROM users WHERE active = true"},
                  "optimizationExplanation": {"_raw_sql": "Replaced SELECT * with explicit columns"},
                  "recommendedIndexes": [],
                  "estimatedPerformanceGain": "Low",
                  "warnings": []
                }
                """;

        LlmStructuredOptimization result = parser.parse(raw);

        assertThat(result.optimizedQuery()).isEqualTo("SELECT id FROM users WHERE active = true");
        assertThat(result.optimizationExplanation()).isEqualTo("Replaced SELECT * with explicit columns");
    }
}
