package com.optisql.exception;

/**
 * Thrown when a query fails read-only safety checks (non-SELECT, blocked DML/DDL, or multiple
 * statements).
 */
public class UnsafeSqlQueryException extends BusinessException {

    public UnsafeSqlQueryException(String message) {
        super(message);
    }
}
