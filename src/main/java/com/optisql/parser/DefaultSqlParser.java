package com.optisql.parser;

import com.optisql.exception.SqlParseException;
import com.optisql.util.SqlTextNormalizer;
import org.springframework.stereotype.Component;

@Component
public class DefaultSqlParser implements SqlParser {

    @Override
    public SqlAst parse(String sql) throws SqlParseException {
        if (sql == null || sql.isBlank()) {
            throw new SqlParseException("SQL must not be empty");
        }
        return new SqlAst(SqlTextNormalizer.normalize(sql));
    }
}
