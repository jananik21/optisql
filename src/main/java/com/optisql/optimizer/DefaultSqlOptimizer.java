package com.optisql.optimizer;

import com.optisql.analyzer.SqlAnalysis;
import com.optisql.parser.SqlAst;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class DefaultSqlOptimizer implements SqlOptimizer {

    @Override
    public SqlOptimizationPlan optimize(SqlAst ast, SqlAnalysis analysis) {
        List<String> suggestions = new ArrayList<>(analysis.hints());
        return new SqlOptimizationPlan(ast.normalizedSql(), suggestions);
    }
}
