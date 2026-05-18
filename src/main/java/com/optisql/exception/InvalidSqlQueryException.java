package com.optisql.exception;

public class InvalidSqlQueryException extends SqlParseException {

    public InvalidSqlQueryException(String message) {
        super(message);
    }
}
