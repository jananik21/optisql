package com.optisql.ai.service.ollama;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.optisql.ai.dto.LlmStructuredOptimization;
import com.optisql.ai.service.LlmOptimizationClient;
import com.optisql.exception.AiOptimizationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;

public class OllamaLlmOptimizationClient implements LlmOptimizationClient {

    private static final Logger log = LoggerFactory.getLogger(OllamaLlmOptimizationClient.class);

    private final ChatModel chatModel;
    private final LlmJsonResponseParser responseParser;

    public OllamaLlmOptimizationClient(ChatModel chatModel, ObjectMapper objectMapper) {
        this.chatModel = chatModel;
        this.responseParser = new LlmJsonResponseParser(objectMapper);
    }

    @Override
    public String providerId() {
        return "ollama";
    }

    @Override
    public LlmStructuredOptimization generateOptimization(String systemPrompt, String userPrompt) {
        log.debug("Invoking Ollama model for SQL optimization");
        try {
            Prompt prompt = new Prompt(
                    new SystemMessage(systemPrompt),
                    new UserMessage(userPrompt));
            String content = chatModel.call(prompt).getResult().getOutput().getText();
            log.debug("Ollama raw response length={}", content != null ? content.length() : 0);
            return parseStructuredResponse(content);
        } catch (AiOptimizationException e) {
            throw e;
        } catch (Exception e) {
            throw new AiOptimizationException("Ollama optimization call failed: " + e.getMessage(), e);
        }
    }

    private LlmStructuredOptimization parseStructuredResponse(String content) {
        if (content == null || content.isBlank()) {
            throw new AiOptimizationException("Ollama returned an empty response");
        }
        try {
            return responseParser.parse(content);
        } catch (Exception e) {
            log.warn(
                    "Failed to parse Ollama JSON response: {} snippet={}",
                    e.getMessage(),
                    snippet(content, 400));
            throw new AiOptimizationException("Failed to parse AI optimization JSON: " + e.getMessage(), e);
        }
    }

    private static String snippet(String content, int max) {
        if (content == null) {
            return "";
        }
        String oneLine = content.replace('\n', ' ').trim();
        return oneLine.length() <= max ? oneLine : oneLine.substring(0, max) + "...";
    }

    static String extractJson(String content) {
        String trimmed = content.trim();
        if (trimmed.startsWith("```")) {
            int start = trimmed.indexOf('{');
            int end = trimmed.lastIndexOf('}');
            if (start >= 0 && end > start) {
                return trimmed.substring(start, end + 1);
            }
        }
        int start = trimmed.indexOf('{');
        int end = trimmed.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return trimmed.substring(start, end + 1);
        }
        return trimmed;
    }
}
