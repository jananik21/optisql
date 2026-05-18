package com.optisql.plan;

/**
 * Database-specific execution plan capture. Add implementations (e.g. MySQL) and register them as
 * Spring beans to extend support.
 */
public interface ExecutionPlanProvider {

    ExecutionPlanDialect getDialect();

  /**
   * Runs {@code EXPLAIN ... FORMAT JSON} (or dialect equivalent) and returns the raw JSON plan.
   *
   * @param sql validated read-only SELECT / WITH query
   */
    String explainAnalyzeJson(String sql);
}
