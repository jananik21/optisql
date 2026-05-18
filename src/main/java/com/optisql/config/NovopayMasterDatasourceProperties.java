package com.optisql.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Mirrors {@code novopay.platform.master.datasource.*} from other Novopay / Trustt services so EXPLAIN uses
 * the same YugabyteDB YSQL database and schema as e.g. trustt-platform-reporting.
 */
@ConfigurationProperties(prefix = "novopay.platform.master.datasource")
public class NovopayMasterDatasourceProperties {

    private String protocol = "jdbc";
    private String subprotocol = "postgresql";
    private String host = "127.0.0.1";
    private int port = 5433;
    private String db = "yugabyte";
    private String username = "yugabyte";
    private String password = "yugabyte";
    private String schemaName = "mfi_reporting";

    public String buildJdbcUrl() {
        String hostOnly = host != null && host.contains(",") ? host.split(",")[0].trim() : host;
        return String.format(
                "%s:%s://%s:%d/%s", protocol, subprotocol, hostOnly, port, db);
    }

    public String buildConnectionInitSql() {
        if (schemaName == null || schemaName.isBlank()) {
            return "";
        }
        return "SET search_path TO " + schemaName.trim() + ", public";
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public String getSubprotocol() {
        return subprotocol;
    }

    public void setSubprotocol(String subprotocol) {
        this.subprotocol = subprotocol;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getDb() {
        return db;
    }

    public void setDb(String db) {
        this.db = db;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getSchemaName() {
        return schemaName;
    }

    public void setSchemaName(String schemaName) {
        this.schemaName = schemaName;
    }
}
