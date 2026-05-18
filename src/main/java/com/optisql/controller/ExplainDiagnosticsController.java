package com.optisql.controller;

import com.optisql.config.NovopayMasterDatasourceProperties;
import com.optisql.config.OptisqlExplainProperties;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/query/explain")
@ConditionalOnBean(name = "explainJdbcTemplate")
public class ExplainDiagnosticsController {

    private final JdbcTemplate jdbcTemplate;
    private final OptisqlExplainProperties explainProperties;
    private final NovopayMasterDatasourceProperties novopayMaster;

    public ExplainDiagnosticsController(
            @Qualifier("explainJdbcTemplate") JdbcTemplate jdbcTemplate,
            OptisqlExplainProperties explainProperties,
            NovopayMasterDatasourceProperties novopayMaster) {
        this.jdbcTemplate = jdbcTemplate;
        this.explainProperties = explainProperties;
        this.novopayMaster = novopayMaster;
    }

    @GetMapping("/status")
    public Map<String, Object> status() {
        Map<String, Object> body = new LinkedHashMap<>();
        var pg = explainProperties.getPostgresql();
        body.put("enabled", pg.isEnabled());
        body.put("useNovopayMasterDatasource", pg.isUseNovopayMasterDatasource());
        body.put(
                "configuredJdbcUrl",
                pg.isUseNovopayMasterDatasource()
                        ? novopayMaster.buildJdbcUrl()
                        : (pg.getJdbcUrl() != null && !pg.getJdbcUrl().isBlank()
                                ? pg.getJdbcUrl()
                                : "not configured"));
        body.put("novopaySchema", novopayMaster.getSchemaName());

        try {
            body.put("currentDatabase", jdbcTemplate.queryForObject("SELECT current_database()", String.class));
            body.put("searchPath", jdbcTemplate.queryForObject("SHOW search_path", String.class));
            Integer tableCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = ?",
                    Integer.class,
                    novopayMaster.getSchemaName());
            body.put("schemaTableCount", tableCount);
            Boolean stagingExists = jdbcTemplate.queryForObject(
                    """
                    SELECT EXISTS (
                      SELECT 1 FROM information_schema.tables
                      WHERE table_schema = ? AND table_name = 'uam_population_staging_table'
                    )
                    """,
                    Boolean.class,
                    novopayMaster.getSchemaName());
            body.put("uamPopulationStagingTableExists", stagingExists);
            body.put("connected", true);
        } catch (Exception e) {
            body.put("connected", false);
            body.put("error", e.getMessage());
        }
        return body;
    }
}
