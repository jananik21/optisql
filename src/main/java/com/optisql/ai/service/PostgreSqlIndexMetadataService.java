package com.optisql.ai.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@Primary
@ConditionalOnBean(name = "explainJdbcTemplate")
public class PostgreSqlIndexMetadataService implements DatabaseIndexMetadataService {

    private static final Logger log = LoggerFactory.getLogger(PostgreSqlIndexMetadataService.class);

    private static final String INDEX_SQL =
            """
            SELECT indexdef
            FROM pg_indexes
            WHERE schemaname NOT IN ('pg_catalog', 'information_schema')
              AND schemaname = ?
              AND tablename = ?
            ORDER BY indexname
            """;

    private static final String INDEX_SQL_TABLE_ONLY =
            """
            SELECT indexdef
            FROM pg_indexes
            WHERE schemaname NOT IN ('pg_catalog', 'information_schema')
              AND tablename = ?
            ORDER BY indexname
            """;

    private final JdbcTemplate jdbcTemplate;

    public PostgreSqlIndexMetadataService(@Qualifier("explainJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<String> fetchIndexesForTables(List<String> tableNames) {
        if (tableNames == null || tableNames.isEmpty()) {
            return List.of();
        }
        Set<String> indexes = new LinkedHashSet<>();
        for (String table : tableNames) {
            try {
                List<String> defs = queryIndexes(table);
                indexes.addAll(defs);
            } catch (Exception e) {
                log.debug("Could not load indexes for table {}: {}", table, e.getMessage());
            }
        }
        return new ArrayList<>(indexes);
    }

    private List<String> queryIndexes(String tableRef) {
        if (tableRef == null || tableRef.isBlank()) {
            return List.of();
        }
        int dot = tableRef.indexOf('.');
        if (dot > 0 && dot < tableRef.length() - 1) {
            String schema = tableRef.substring(0, dot);
            String table = tableRef.substring(dot + 1);
            return jdbcTemplate.query(INDEX_SQL, (rs, rowNum) -> rs.getString("indexdef"), schema, table);
        }
        String bareTable = tableRef.contains(".") ? tableRef.substring(tableRef.lastIndexOf('.') + 1) : tableRef;
        return jdbcTemplate.query(INDEX_SQL_TABLE_ONLY, (rs, rowNum) -> rs.getString("indexdef"), bareTable);
    }
}
