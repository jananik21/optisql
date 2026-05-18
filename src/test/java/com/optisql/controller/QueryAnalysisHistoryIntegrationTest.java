package com.optisql.controller;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
class QueryAnalysisHistoryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void analyzeQuery_persistsHistoryEntry() throws Exception {
        mockMvc.perform(post("/api/v1/query/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\":\"SELECT id FROM users WHERE active = true\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").exists());

        mockMvc.perform(get("/api/v1/query/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].originalQuery").value("SELECT id FROM users WHERE active = true"))
                .andExpect(jsonPath("$[0].optimizedQuery").exists())
                .andExpect(jsonPath("$[0].score").isNumber())
                .andExpect(jsonPath("$[0].createdAt").exists());
    }
}
