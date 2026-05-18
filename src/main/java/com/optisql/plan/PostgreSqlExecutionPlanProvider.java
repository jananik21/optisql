package com.optisql.plan;

import com.optisql.config.OptisqlExplainProperties;
import com.optisql.exception.ExecutionPlanException;
import com.optisql.parser.ParsedQueryParsingService;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnBean(name = "explainJdbcTemplate")
public class PostgreSqlExecutionPlanProvider implements ExecutionPlanProvider {

    private static final String EXPLAIN_PREFIX = "EXPLAIN (ANALYZE, FORMAT JSON) ";

    private final JdbcTemplate jdbcTemplate;
    private final ParsedQueryParsingService parsedQueryParsingService;
    private final int queryTimeoutSeconds;

    public PostgreSqlExecutionPlanProvider(
            @Qualifier("explainJdbcTemplate") JdbcTemplate jdbcTemplate,
            ParsedQueryParsingService parsedQueryParsingService,
            OptisqlExplainProperties explainProperties) {
        this.jdbcTemplate = jdbcTemplate;
        this.parsedQueryParsingService = parsedQueryParsingService;
        this.queryTimeoutSeconds = explainProperties.getQueryTimeoutSeconds();
    }

    @Override
    public ExecutionPlanDialect getDialect() {
        return ExecutionPlanDialect.POSTGRESQL;
    }

    @Override
    public String explainAnalyzeJson(String sql) {
        String explainSql = buildExplainStatement(sql);
        try {
            List<String> planFragments = jdbcTemplate.query(
                    preparedStatementCreator(explainSql), (ResultSet rs, int rowNum) -> rs.getString(1));
            if (planFragments.isEmpty()) {
                throw new ExecutionPlanException("PostgreSQL returned no execution plan rows");
            }
            return planFragments.stream().collect(Collectors.joining("\n"));
        } catch (DataAccessException e) {
            throw mapDataAccessException(e);
        }
    }

    /**
     * Validates the query then runs EXPLAIN on the original SQL. JSQLParser's {@code Select#toString()} can
     * turn {@code schema.table} into a single quoted identifier ({@code "schema.table"}), which PostgreSQL /
     * YugabyteDB reject — so we must not round-trip through the parser for EXPLAIN.
     */
    private String buildExplainStatement(String sql) {
        parsedQueryParsingService.parseStructured(sql);
        return EXPLAIN_PREFIX + normalizeSelectSql(sql);
    }

    static String normalizeSelectSql(String sql) {
        String trimmed = sql == null ? "" : sql.trim();
        while (trimmed.endsWith(";")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1).trim();
        }
        return trimmed;
    }

    private PreparedStatementCreator preparedStatementCreator(String explainSql) {
        return connection -> {
            PreparedStatement statement = connection.prepareStatement(explainSql);
            statement.setQueryTimeout(queryTimeoutSeconds);
            return statement;
        };
    }

    private ExecutionPlanException mapDataAccessException(DataAccessException e) {
        Throwable cause = e.getMostSpecificCause();
        if (cause instanceof SQLTimeoutException) {
            return new ExecutionPlanException(
                    "Execution plan query timed out after " + queryTimeoutSeconds + " seconds", cause);
        }
        if (cause instanceof SQLException sqlEx) {
            String state = sqlEx.getSQLState();
            if (state != null && state.startsWith("57")) {
                return new ExecutionPlanException("Execution plan query was cancelled or timed out", cause);
            }
            if ("42P01".equals(state)) {
                String pgMessage = sqlEx.getMessage() != null ? sqlEx.getMessage() : "undefined relation";
                return new ExecutionPlanException(
                        "Table or view not found in the explain database ("
                                + pgMessage
                                + "). Use an existing name, often "
                                + "mfi_reporting.<table> (e.g. mfi_reporting.uam_population_staging_table). "
                                + "Ensure the engine runs with profile yb and YugabyteDB is up on port 5433.",
                        cause);
            }
            return new ExecutionPlanException(
                    "Failed to obtain PostgreSQL execution plan: " + sqlEx.getMessage(), cause);
        }
        return new ExecutionPlanException("Failed to obtain PostgreSQL execution plan: " + e.getMessage(), e);
    }
}
