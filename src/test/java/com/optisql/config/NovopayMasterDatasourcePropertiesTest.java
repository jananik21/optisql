package com.optisql.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class NovopayMasterDatasourcePropertiesTest {

    @Test
    void buildsJdbcUrlAndSearchPathLikeReportingApp() {
        NovopayMasterDatasourceProperties props = new NovopayMasterDatasourceProperties();
        props.setHost("127.0.0.1");
        props.setPort(5433);
        props.setDb("yugabyte");
        props.setSchemaName("mfi_reporting");

        assertThat(props.buildJdbcUrl()).isEqualTo("jdbc:postgresql://127.0.0.1:5433/yugabyte");
        assertThat(props.buildConnectionInitSql()).isEqualTo("SET search_path TO mfi_reporting, public");
    }
}
