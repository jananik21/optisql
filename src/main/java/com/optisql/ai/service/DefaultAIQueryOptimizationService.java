package com.optisql.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.optisql.ai.config.OptisqlAiProperties;
import com.optisql.ai.dto.AIOptimizationRequest;
import com.optisql.ai.dto.AIOptimizationResponse;
import com.optisql.ai.dto.LlmStructuredOptimization;
import com.optisql.ai.prompt.SqlOptimizationPromptBuilder;
import com.optisql.ai.service.ollama.OllamaLlmOptimizationClient;
import com.optisql.exception.AiOptimizationException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class DefaultAIQueryOptimizationService implements AIQueryOptimizationService {

    private static final Logger log = LoggerFactory.getLogger(DefaultAIQueryOptimizationService.class);

    private final OptisqlAiProperties aiProperties;
    private final SqlOptimizationPromptBuilder promptBuilder;
    private final ObjectProvider<ChatModel> chatModelProvider;
    private final ObjectProvider<OllamaConnectivityChecker> connectivityChecker;
    private final ObjectProvider<ExecutorService> aiOptimizationExecutor;
    private final ObjectMapper objectMapper;

    public DefaultAIQueryOptimizationService(
            OptisqlAiProperties aiProperties,
            SqlOptimizationPromptBuilder promptBuilder,
            ObjectProvider<ChatModel> chatModelProvider,
            ObjectProvider<OllamaConnectivityChecker> connectivityChecker,
            @Qualifier("aiOptimizationExecutor") ObjectProvider<ExecutorService> aiOptimizationExecutor,
            @Qualifier("aiObjectMapper") ObjectMapper aiObjectMapper) {
        this.aiProperties = aiProperties;
        this.promptBuilder = promptBuilder;
        this.chatModelProvider = chatModelProvider;
        this.connectivityChecker = connectivityChecker;
        this.aiOptimizationExecutor = aiOptimizationExecutor;
        this.objectMapper = aiObjectMapper;
    }

    @Override
    public boolean isAvailable() {
        if (!aiProperties.enabled() || chatModelProvider.getIfAvailable() == null) {
            return false;
        }
        OllamaConnectivityChecker checker = connectivityChecker.getIfAvailable();
        return checker == null || checker.isReachable();
    }

    @Override
    public AIOptimizationResponse optimize(AIOptimizationRequest request) {
        ChatModel chatModel = chatModelProvider.getIfAvailable();
        if (!aiProperties.enabled() || chatModel == null) {
            throw new AiOptimizationException("AI optimization is disabled or Ollama ChatModel is not available");
        }

        OllamaConnectivityChecker checker = connectivityChecker.getIfAvailable();
        if (checker != null && !checker.isReachable()) {
            throw new AiOptimizationException("Ollama is not reachable; using rule-based optimization");
        }

        ExecutorService executor = aiOptimizationExecutor.getIfAvailable();
        if (executor == null) {
            return runOptimization(chatModel, request);
        }

        try {
            return executor
                    .submit(() -> runOptimization(chatModel, request))
                    .get(aiProperties.requestTimeoutSeconds(), TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            throw new AiOptimizationException(
                    "AI optimization timed out after " + aiProperties.requestTimeoutSeconds() + " seconds", e);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof AiOptimizationException aiEx) {
                throw aiEx;
            }
            throw new AiOptimizationException(
                    "AI optimization failed: " + (cause != null ? cause.getMessage() : e.getMessage()), cause);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AiOptimizationException("AI optimization interrupted", e);
        }
    }

    private AIOptimizationResponse runOptimization(ChatModel chatModel, AIOptimizationRequest request) {
        LlmOptimizationClient client = new OllamaLlmOptimizationClient(chatModel, objectMapper);

        String systemPrompt = promptBuilder.buildSystemPrompt();
        String userPrompt = promptBuilder.buildUserPrompt(request);
        log.info(
                "Generating AI optimization via provider={} promptChars={}",
                client.providerId(),
                userPrompt.length());

        if (userPrompt.length() > aiProperties.maxPromptChars()) {
            throw new AiOptimizationException("Prompt exceeds maximum allowed size");
        }

        LlmStructuredOptimization structured = client.generateOptimization(systemPrompt, userPrompt);
        log.info("AI optimization response received from provider={}", client.providerId());

        return mapResponse(structured);
    }

    private static AIOptimizationResponse mapResponse(LlmStructuredOptimization structured) {
        if (structured.optimizedQuery() == null || structured.optimizedQuery().isBlank()) {
            throw new AiOptimizationException("AI did not return an optimized query");
        }
        return AIOptimizationResponse.builder()
                .optimizedQuery(structured.optimizedQuery().trim())
                .optimizationExplanation(
                        structured.optimizationExplanation() != null
                                ? structured.optimizationExplanation()
                                : "")
                .recommendedIndexes(
                        structured.recommendedIndexes() != null
                                ? structured.recommendedIndexes()
                                : List.of())
                .estimatedPerformanceGain(
                        structured.estimatedPerformanceGain() != null
                                ? structured.estimatedPerformanceGain()
                                : "Not estimated")
                .warnings(structured.warnings() != null ? structured.warnings() : List.of())
                .build();
    }
}
