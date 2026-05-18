package com.optisql.plan;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PostgreSqlExecutionPlanProviderTest {

    @Test
    void normalizeSelectSql_preservesSchemaQualifiedTable() {
        String sql =
                "SELECT COUNT(*) FROM mfi_reporting.uam_population_staging_table WHERE creation_date_time < '2025-01-01';";
        assertThat(PostgreSqlExecutionPlanProvider.normalizeSelectSql(sql))
                .isEqualTo(
                        "SELECT COUNT(*) FROM mfi_reporting.uam_population_staging_table WHERE creation_date_time < '2025-01-01'");
    }

    @Test
    void normalizeSelectSql_stripsTrailingSemicolon() {
        assertThat(PostgreSqlExecutionPlanProvider.normalizeSelectSql("SELECT 1;"))
                .isEqualTo("SELECT 1");
    }
}
