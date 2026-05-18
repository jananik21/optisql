package com.optisql.config;

import com.optisql.plan.ExecutionPlanDialect;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

@ConfigurationProperties(prefix = "optisql.explain")
public class OptisqlExplainProperties {

    private int queryTimeoutSeconds = 30;
    private ExecutionPlanDialect defaultDialect = ExecutionPlanDialect.POSTGRESQL;

    private final Postgresql postgresql = new Postgresql();

    public int getQueryTimeoutSeconds() {
        return queryTimeoutSeconds;
    }

    public void setQueryTimeoutSeconds(int queryTimeoutSeconds) {
        if (queryTimeoutSeconds <= 0) {
            this.queryTimeoutSeconds = 30;
        } else {
            this.queryTimeoutSeconds = queryTimeoutSeconds;
        }
    }

    public ExecutionPlanDialect getDefaultDialect() {
        return defaultDialect;
    }

    public void setDefaultDialect(ExecutionPlanDialect defaultDialect) {
        this.defaultDialect = defaultDialect != null ? defaultDialect : ExecutionPlanDialect.POSTGRESQL;
    }

    @NestedConfigurationProperty
    public Postgresql getPostgresql() {
        return postgresql;
    }

    public static class Postgresql {

        private boolean enabled = false;
        /**
         * When true, JDBC URL / credentials / default schema come from {@code novopay.platform.master.datasource.*}
         * (same properties as trustt-platform-reporting and other Novopay services).
         */
        private boolean useNovopayMasterDatasource = false;
        private String jdbcUrl = "";
        private String username = "postgres";
        private String password = "";
        /** Run on each pooled connection, e.g. {@code SET search_path TO my_schema, public}. */
        private String connectionInitSql = "";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public boolean isUseNovopayMasterDatasource() {
            return useNovopayMasterDatasource;
        }

        public void setUseNovopayMasterDatasource(boolean useNovopayMasterDatasource) {
            this.useNovopayMasterDatasource = useNovopayMasterDatasource;
        }

        public String getJdbcUrl() {
            return jdbcUrl;
        }

        public void setJdbcUrl(String jdbcUrl) {
            this.jdbcUrl = jdbcUrl != null ? jdbcUrl : "";
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username != null ? username : "postgres";
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password != null ? password : "";
        }

        public String getConnectionInitSql() {
            return connectionInitSql;
        }

        public void setConnectionInitSql(String connectionInitSql) {
            this.connectionInitSql = connectionInitSql != null ? connectionInitSql : "";
        }
    }
}
