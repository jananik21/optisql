package com.optisql.ai.service.ollama;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class OllamaLlmOptimizationClientTest {

    @Test
    void extractJsonPullsObjectFromFencedResponse() {
        String raw =
                """
                Some intro text
                ```json
                {"optimizedQuery":"SELECT 1"}
                ```
                """;

        assertThat(OllamaLlmOptimizationClient.extractJson(raw))
                .isEqualTo("{\"optimizedQuery\":\"SELECT 1\"}");
    }
}
