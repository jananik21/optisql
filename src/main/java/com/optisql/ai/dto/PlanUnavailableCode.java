package com.optisql.ai.dto;

/**
 * Why {@link ExecutionInsights} has no live PostgreSQL plan. Lets the UI show targeted guidance instead of
 * a generic empty state.
 */
public enum PlanUnavailableCode {
    EXPLAIN_DISABLED,
    MISSING_RELATION,
    TIMEOUT,
    ERROR
}
