package com.optisql.util;

public final class SqlTextNormalizer {

    private SqlTextNormalizer() {
    }

    public static String normalize(String sql) {
        return sql.trim().replaceAll("\\s+", " ");
    }
}
