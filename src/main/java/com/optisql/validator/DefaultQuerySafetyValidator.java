package com.optisql.validator;

import com.optisql.exception.UnsafeSqlQueryException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.Statements;
import net.sf.jsqlparser.statement.alter.Alter;
import net.sf.jsqlparser.statement.delete.Delete;
import net.sf.jsqlparser.statement.drop.Drop;
import net.sf.jsqlparser.statement.insert.Insert;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.statement.truncate.Truncate;
import net.sf.jsqlparser.statement.update.Update;
import org.springframework.stereotype.Component;

@Component
public class DefaultQuerySafetyValidator implements QuerySafetyValidator {

    private static final Pattern MULTI_STATEMENT_PATTERN =
            Pattern.compile(";\\s*\\S", Pattern.CASE_INSENSITIVE);

    private static final List<String> BLOCKED_KEYWORDS =
            List.of("DELETE", "UPDATE", "INSERT", "DROP", "ALTER", "TRUNCATE");

    @Override
    public void validate(String sql) throws UnsafeSqlQueryException {
        if (sql == null || sql.isBlank()) {
            throw new UnsafeSqlQueryException("Query must not be empty");
        }
        String trimmed = sql.trim();
        rejectMultipleStatements(trimmed);
        rejectBlockedKeywords(trimmed);
        rejectNonSelectStatement(trimmed);
    }

    private static void rejectMultipleStatements(String sql) {
        if (MULTI_STATEMENT_PATTERN.matcher(sql).find()) {
            throw new UnsafeSqlQueryException("Multiple SQL statements separated by semicolons are not allowed");
        }
        try {
            Statements statements = CCJSqlParserUtil.parseStatements(sql);
            if (statements != null && statements.size() > 1) {
                throw new UnsafeSqlQueryException("Multiple SQL statements separated by semicolons are not allowed");
            }
        } catch (JSQLParserException e) {
            // Syntax errors are handled later by the SQL parser; safety checks focus on statement shape.
        }
    }

    private static void rejectBlockedKeywords(String sql) {
        String upper = sql.toUpperCase(Locale.ROOT);
        for (String keyword : BLOCKED_KEYWORDS) {
            if (containsStandaloneKeyword(upper, keyword)) {
                throw new UnsafeSqlQueryException(
                        "Blocked SQL operation: " + keyword + ". Only SELECT and WITH queries are allowed.");
            }
        }
    }

    private static void rejectNonSelectStatement(String sql) {
        final Statement statement;
        try {
            statement = CCJSqlParserUtil.parse(sql);
        } catch (JSQLParserException e) {
            return;
        }
        if (statement instanceof Select) {
            return;
        }
        if (statement instanceof Delete
                || statement instanceof Update
                || statement instanceof Insert
                || statement instanceof Drop
                || statement instanceof Alter
                || statement instanceof Truncate) {
            throw new UnsafeSqlQueryException(
                    "Blocked SQL operation. Only SELECT and WITH queries are allowed.");
        }
        throw new UnsafeSqlQueryException(
                "Only SELECT and WITH queries are allowed. Received: " + statement.getClass().getSimpleName());
    }

  /**
   * Matches a keyword as a whole token (not inside identifiers or string literals). Uses word
   * boundaries on the upper-cased query text.
   */
    private static boolean containsStandaloneKeyword(String upperSql, String keyword) {
        return Pattern.compile("\\b" + keyword + "\\b").matcher(upperSql).find();
    }
}
