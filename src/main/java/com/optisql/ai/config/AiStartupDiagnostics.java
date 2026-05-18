package com.optisql.ai.config;

import com.optisql.ai.service.AIQueryOptimizationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "optisql.ai", name = "enabled", havingValue = "true")
public class AiStartupDiagnostics {

    private static final Logger log = LoggerFactory.getLogger(AiStartupDiagnostics.class);

    @Bean
    ApplicationRunner aiReadinessLogger(
            OptisqlAiProperties aiProperties,
            org.springframework.beans.factory.ObjectProvider<ChatModel> chatModel,
            AIQueryOptimizationService aiQueryOptimizationService) {
        return args -> {
            boolean chatModelPresent = chatModel.getIfAvailable() != null;
            log.info(
                    "OptiSQL AI: enabled={}, chatModelBean={}, optimizationServiceAvailable={}",
                    aiProperties.enabled(),
                    chatModelPresent,
                    aiQueryOptimizationService.isAvailable());
            if (!chatModelPresent) {
                log.warn(
                        "Ollama ChatModel bean missing. Pull deepseek-coder:latest and restart, or check spring.ai.ollama.base-url");
            }
        };
    }
}
