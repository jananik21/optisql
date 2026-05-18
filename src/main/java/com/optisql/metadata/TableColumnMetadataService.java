package com.optisql.metadata;

import com.optisql.config.NovopayMasterDatasourceProperties;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@ConditionalOnBean(name = "explainJdbcTemplate")
public class TableColumnMetadataService {

    private static final Logger log = LoggerFactory.getLogger(TableColumnMetadataService.class);

    private static final String COLUMNS_SQL =
            """
            SELECT column_name
            FROM information_schema.columns
            WHERE table_schema = ? AND table_name = ?
            ORDER BY ordinal_position
            """;

    private final JdbcTemplate jdbcTemplate;
    private final String defaultSchema;
    private final Map<String, List<String>> cache = new ConcurrentHashMap<>();

    public TableColumnMetadataService(
            @Qualifier("explainJdbcTemplate") JdbcTemplate jdbcTemplate,
            NovopayMasterDatasourceProperties novopayMaster) {
        this.jdbcTemplate = jdbcTemplate;
        this.defaultSchema = novopayMaster.getSchemaName();
    }

    public List<String> getColumnNames(String schema, String table) {
        if (!StringUtils.hasText(table)) {
            return List.of();
        }
        String resolvedSchema = StringUtils.hasText(schema) ? schema.trim() : defaultSchema;
        String key = resolvedSchema.toLowerCase() + "." + table.toLowerCase();
        return cache.computeIfAbsent(key, k -> loadColumns(resolvedSchema, table.trim()));
    }

    private List<String> loadColumns(String schema, String table) {
        try {
            List<String> columns = jdbcTemplate.query(
                    COLUMNS_SQL, (rs, rowNum) -> rs.getString("column_name"), schema, table);
            log.debug("Loaded {} columns for {}.{}", columns.size(), schema, table);
            return List.copyOf(columns);
        } catch (Exception e) {
            log.debug("Could not load columns for {}.{}: {}", schema, table, e.getMessage());
            return List.of();
        }
    }
}
