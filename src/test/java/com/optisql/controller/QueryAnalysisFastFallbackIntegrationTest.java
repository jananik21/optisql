package com.optisql.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class QueryAnalysisFastFallbackIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void analyzeQuery_fallsBackQuicklyWhenOllamaUnreachable() throws Exception {
        long startMs = System.currentTimeMillis();

        mockMvc.perform(post("/api/v1/query/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\":\"SELECT id FROM users\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.optimizedQuery").exists())
                .andExpect(jsonPath("$.score").isNumber());

        long elapsedMs = System.currentTimeMillis() - startMs;
        if (elapsedMs > 15_000) {
            throw new AssertionError("Analyze took too long without Ollama: " + elapsedMs + "ms");
        }
    }
}
