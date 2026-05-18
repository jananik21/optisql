package com.optisql.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
@ConditionalOnBean(name = ExecutionPlanDataSourceConfiguration.EXPLAIN_JDBC_TEMPLATE)
public class ExplainDatabaseStartupVerifier {

    private static final Logger log = LoggerFactory.getLogger(ExplainDatabaseStartupVerifier.class);

    @Bean
    ApplicationRunner verifyExplainDatabase(
            @Qualifier(ExecutionPlanDataSourceConfiguration.EXPLAIN_JDBC_TEMPLATE) JdbcTemplate jdbcTemplate,
            NovopayMasterDatasourceProperties novopayMaster) {
        return args -> {
            try {
                String database = jdbcTemplate.queryForObject("SELECT current_database()", String.class);
                String searchPath = jdbcTemplate.queryForObject("SHOW search_path", String.class);
                Integer mfiTables = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = ?",
                        Integer.class,
                        novopayMaster.getSchemaName());
                Boolean stagingExists = jdbcTemplate.queryForObject(
                        """
                        SELECT EXISTS (
                          SELECT 1 FROM information_schema.tables
                          WHERE table_schema = ? AND table_name = 'uam_population_staging_table'
                        )
                        """,
                        Boolean.class,
                        novopayMaster.getSchemaName());
                log.info(
                        "OptiSQL explain DB ready: database={}, search_path={}, schema {} tables={}, "
                                + "uam_population_staging_table={}. Diagnostics: GET /api/v1/query/explain/status",
                        database,
                        searchPath,
                        novopayMaster.getSchemaName(),
                        mfiTables,
                        stagingExists);
                if (!Boolean.TRUE.equals(stagingExists)) {
                    log.warn(
                            "mfi_reporting.uam_population_staging_table not visible on this connection ({}). "
                                    + "Check NOVOPAY_DATASOURCE_DB / port 5433 / Yugabyte is running.",
                            novopayMaster.buildJdbcUrl());
                }
            } catch (Exception e) {
                log.error(
                        "OptiSQL could not verify explain database ({}). Plans/benchmarks will fail until "
                                + "YugabyteDB is reachable at {}. Error: {}",
                        novopayMaster.buildJdbcUrl(),
                        novopayMaster.getHost() + ":" + novopayMaster.getPort(),
                        e.getMessage());
            }
        };
    }
}
