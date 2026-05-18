package com.optisql.parser;

import com.optisql.exception.SqlParseException;

public interface SqlParser {

    SqlAst parse(String sql) throws SqlParseException;
}
