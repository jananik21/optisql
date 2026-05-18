package com.optisql.parser;

import com.optisql.dto.ParsedQuery;
import com.optisql.exception.SqlParseException;

public interface ParsedQueryParsingService {

    ParsedQuery parse(String sql) throws SqlParseException;

    StructuredSqlParse parseStructured(String sql) throws SqlParseException;
}
