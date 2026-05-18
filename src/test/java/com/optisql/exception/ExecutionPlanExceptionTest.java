package com.optisql.exception;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.SQLException;
import org.junit.jupiter.api.Test;

class ExecutionPlanExceptionTest {

    @Test
    void isUndefinedRelation_trueWhenCauseChainHas42P01() {
        SQLException sql = new SQLException("relation \"x\" does not exist", "42P01");
        ExecutionPlanException e = new ExecutionPlanException("wrapped", sql);

        assertThat(e.isUndefinedRelation()).isTrue();
    }

    @Test
    void isUndefinedRelation_falseForOtherSqlStates() {
        SQLException sql = new SQLException("syntax error", "42601");
        ExecutionPlanException e = new ExecutionPlanException("wrapped", sql);

        assertThat(e.isUndefinedRelation()).isFalse();
    }
}
