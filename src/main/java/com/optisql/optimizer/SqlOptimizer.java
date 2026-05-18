package com.optisql.optimizer;

import com.optisql.analyzer.SqlAnalysis;
import com.optisql.parser.SqlAst;

public interface SqlOptimizer {

    SqlOptimizationPlan optimize(SqlAst ast, SqlAnalysis analysis);
}
