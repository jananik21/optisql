package com.optisql.exception;

import java.sql.SQLException;

public class ExecutionPlanException extends BusinessException {

    public ExecutionPlanException(String message) {
        super(message);
    }

    public ExecutionPlanException(String message, Throwable cause) {
        super(message);
        initCause(cause);
    }

    /**
     * PostgreSQL {@code 42P01 undefined_table} — the explain database does not contain a referenced relation.
     */
    public boolean isUndefinedRelation() {
        for (Throwable c = getCause(); c != null; c = c.getCause()) {
            if (c instanceof SQLException sql && "42P01".equals(sql.getSQLState())) {
                return true;
            }
        }
        return false;
    }
}
