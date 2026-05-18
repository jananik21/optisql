package com.optisql;

import com.optisql.ai.config.OptisqlAiProperties;
import com.optisql.analyzer.benchmark.config.OptisqlBenchmarkProperties;
import com.optisql.config.NovopayMasterDatasourceProperties;
import com.optisql.config.OptisqlExplainProperties;
import com.optisql.config.OptisqlProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({
    OptisqlProperties.class,
    OptisqlExplainProperties.class,
    NovopayMasterDatasourceProperties.class,
    OptisqlAiProperties.class,
    OptisqlBenchmarkProperties.class
})
public class OptisqlApplication {

    public static void main(String[] args) {
        SpringApplication.run(OptisqlApplication.class, args);
    }
}
