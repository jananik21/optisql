package com.optisql.analyzer;

import com.optisql.parser.SqlAst;

public interface SqlAnalyzer {

    SqlAnalysis analyze(SqlAst ast);
}
