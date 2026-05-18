package com.optisql.analyzer;

import com.optisql.parser.SqlAst;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class DefaultSqlAnalyzer implements SqlAnalyzer {

    @Override
    public SqlAnalysis analyze(SqlAst ast) {
        List<String> warnings = new ArrayList<>();
        List<String> hints = new ArrayList<>();
        String sql = ast.normalizedSql();
        if (sql.toLowerCase().contains("select *")) {
            hints.add("Consider listing columns explicitly instead of SELECT *.");
        }
        return new SqlAnalysis(warnings, hints);
    }
}
