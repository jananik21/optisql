package com.optisql.ai.service;

import com.optisql.ai.dto.LlmStructuredOptimization;

/**
 * Abstraction over LLM providers (Ollama today; OpenAI, Azure, etc. later).
 */
public interface LlmOptimizationClient {

    String providerId();

    LlmStructuredOptimization generateOptimization(String systemPrompt, String userPrompt);
}
