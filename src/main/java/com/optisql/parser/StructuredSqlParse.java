package com.optisql.parser;

import com.optisql.dto.ParsedQuery;
import net.sf.jsqlparser.statement.select.Select;

public record StructuredSqlParse(Select rootSelect, ParsedQuery parsedQuery) {}
