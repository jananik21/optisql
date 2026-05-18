package com.optisql.validator;

import com.optisql.exception.UnsafeSqlQueryException;

/**
 * Validates that incoming SQL is safe for read-only analysis (SELECT / WITH only, no multi-statement
 * batches).
 */
public interface QuerySafetyValidator {

    void validate(String sql) throws UnsafeSqlQueryException;
}
