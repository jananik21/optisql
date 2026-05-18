package com.optisql.validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.optisql.exception.UnsafeSqlQueryException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DefaultQuerySafetyValidatorTest {

    private DefaultQuerySafetyValidator validator;

    @BeforeEach
    void setUp() {
        validator = new DefaultQuerySafetyValidator();
    }

    @Test
    void allowsSelect() {
        assertDoesNotThrow(() -> validator.validate("SELECT id, name FROM users WHERE active = true"));
    }

    @Test
    void allowsWithClause() {
        assertDoesNotThrow(() -> validator.validate(
                "WITH active_users AS (SELECT id FROM users WHERE active = 1) SELECT * FROM active_users"));
    }

    @Test
    void blocksDelete() {
        assertThrows(UnsafeSqlQueryException.class, () -> validator.validate("DELETE FROM users"));
    }

    @Test
    void blocksMultipleStatements() {
        assertThrows(
                UnsafeSqlQueryException.class,
                () -> validator.validate("SELECT 1 FROM dual; DELETE FROM users"));
    }

    @Test
    void blocksUpdate() {
        assertThrows(UnsafeSqlQueryException.class, () -> validator.validate("UPDATE users SET name = 'x'"));
    }
}
