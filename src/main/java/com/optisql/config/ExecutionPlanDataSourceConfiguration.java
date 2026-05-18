package com.optisql.config;

import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StringUtils;

@Configuration
public class ExecutionPlanDataSourceConfiguration {

    private static final Logger log = LoggerFactory.getLogger(ExecutionPlanDataSourceConfiguration.class);

    public static final String EXPLAIN_JDBC_TEMPLATE = "explainJdbcTemplate";

    private static final String DEFAULT_EXPLAIN_JDBC_URL = "jdbc:postgresql://127.0.0.1:5432/optisql";

    @Bean(name = "explainPostgreSqlDataSource")
    @ConditionalOnProperty(prefix = "optisql.explain.postgresql", name = "enabled", havingValue = "true")
    public DataSource explainPostgreSqlDataSource(
            OptisqlExplainProperties properties, NovopayMasterDatasourceProperties novopayMaster) {
        OptisqlExplainProperties.Postgresql pg = properties.getPostgresql();
        String jdbcUrl = resolveExplainJdbcUrl(pg, novopayMaster);
        String username = resolveUsername(pg, novopayMaster);
        String password = resolvePassword(pg, novopayMaster);
        String connectionInitSql = resolveConnectionInitSql(pg, novopayMaster);

        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(jdbcUrl);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setDriverClassName("org.postgresql.Driver");
        dataSource.setPoolName("optisql-explain-pg");
        dataSource.setMaximumPoolSize(3);
        dataSource.setConnectionTimeout(10_000);
        if (StringUtils.hasText(connectionInitSql)) {
            dataSource.setConnectionInitSql(connectionInitSql.trim());
        }
        log.info(
                "OptiSQL EXPLAIN datasource: url={}, user={}, novopayMaster={}, connectionInitSql={}",
                jdbcUrl,
                username,
                pg.isUseNovopayMasterDatasource(),
                StringUtils.hasText(connectionInitSql) ? "set" : "none");
        return dataSource;
    }

    private static String resolveUsername(
            OptisqlExplainProperties.Postgresql pg, NovopayMasterDatasourceProperties novopayMaster) {
        if (pg.isUseNovopayMasterDatasource()) {
            return StringUtils.hasText(novopayMaster.getUsername()) ? novopayMaster.getUsername() : "yugabyte";
        }
        return StringUtils.hasText(pg.getUsername()) ? pg.getUsername() : "postgres";
    }

    private static String resolvePassword(
            OptisqlExplainProperties.Postgresql pg, NovopayMasterDatasourceProperties novopayMaster) {
        if (pg.isUseNovopayMasterDatasource()) {
            return novopayMaster.getPassword() != null ? novopayMaster.getPassword() : "";
        }
        return pg.getPassword() != null ? pg.getPassword() : "";
    }

    private static String resolveConnectionInitSql(
            OptisqlExplainProperties.Postgresql pg, NovopayMasterDatasourceProperties novopayMaster) {
        if (StringUtils.hasText(pg.getConnectionInitSql())) {
            return pg.getConnectionInitSql();
        }
        if (pg.isUseNovopayMasterDatasource()) {
            return novopayMaster.buildConnectionInitSql();
        }
        return "";
    }

    /**
     * Resolves JDBC URL: bound property, then non-blank env var, then local dev default.
     * Empty {@code OPTISQL_EXPLAIN_POSTGRESQL_JDBC_URL} would otherwise wipe Spring's default placeholder.
     */
    static String resolveExplainJdbcUrl(
            OptisqlExplainProperties.Postgresql pg, NovopayMasterDatasourceProperties novopayMaster) {
        if (pg.isUseNovopayMasterDatasource()) {
            return novopayMaster.buildJdbcUrl();
        }
        if (StringUtils.hasText(pg.getJdbcUrl())) {
            return pg.getJdbcUrl().trim();
        }
        String env = System.getenv("OPTISQL_EXPLAIN_POSTGRESQL_JDBC_URL");
        if (StringUtils.hasText(env)) {
            return env.trim();
        }
        log.warn(
                "optisql.explain.postgresql.jdbc-url is blank; using default {}. "
                        + "Set optisql.explain.postgresql.jdbc-url or OPTISQL_EXPLAIN_POSTGRESQL_JDBC_URL to override.",
                DEFAULT_EXPLAIN_JDBC_URL);
        return DEFAULT_EXPLAIN_JDBC_URL;
    }

    @Bean(name = EXPLAIN_JDBC_TEMPLATE)
    @ConditionalOnProperty(prefix = "optisql.explain.postgresql", name = "enabled", havingValue = "true")
    public JdbcTemplate explainJdbcTemplate(
            @Qualifier("explainPostgreSqlDataSource") DataSource explainPostgreSqlDataSource) {
        return new JdbcTemplate(explainPostgreSqlDataSource);
    }
}
