package com.optisql.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class ExplainStartupDiagnostics {

    private static final Logger log = LoggerFactory.getLogger(ExplainStartupDiagnostics.class);

    @Bean
    ApplicationRunner explainReadinessLogger(
            OptisqlExplainProperties explainProperties,
            NovopayMasterDatasourceProperties novopayMaster,
            @Qualifier(ExecutionPlanDataSourceConfiguration.EXPLAIN_JDBC_TEMPLATE)
                    ObjectProvider<JdbcTemplate> explainJdbcTemplate) {
        return args -> {
            OptisqlExplainProperties.Postgresql pg = explainProperties.getPostgresql();
            boolean enabled = pg != null && pg.isEnabled();
            boolean jdbcPresent = explainJdbcTemplate.getIfAvailable() != null;
            log.info(
                    "OptiSQL EXPLAIN: postgresql.enabled={}, useNovopayMaster={}, explainJdbcTemplate={}, jdbcUrl={}",
                    enabled,
                    pg != null && pg.isUseNovopayMasterDatasource(),
                    jdbcPresent,
                    enabled && pg != null
                            ? ExecutionPlanDataSourceConfiguration.resolveExplainJdbcUrl(pg, novopayMaster)
                            : "n/a");
            if (enabled && !jdbcPresent) {
                log.warn(
                        "PostgreSQL EXPLAIN is enabled but explainJdbcTemplate is missing. "
                                + "Check optisql.explain.postgresql settings.");
            }
            if (!enabled) {
                log.info(
                        "Execution plan visualization requires EXPLAIN. "
                                + "Run with --spring.profiles.active=yb (default for bootRun) or set "
                                + "OPTISQL_EXPLAIN_POSTGRESQL_ENABLED=true");
            }
        };
    }
}
