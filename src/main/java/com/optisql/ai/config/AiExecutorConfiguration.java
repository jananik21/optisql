package com.optisql.ai.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "optisql.ai", name = "enabled", havingValue = "true")
public class AiExecutorConfiguration {

    @Bean(name = "aiOptimizationExecutor", destroyMethod = "shutdown")
    public ExecutorService aiOptimizationExecutor() {
        ThreadFactory factory = runnable -> {
            Thread thread = new Thread(runnable, "optisql-ai-optimization");
            thread.setDaemon(true);
            return thread;
        };
        return Executors.newCachedThreadPool(factory);
    }
}
