package com.optisql.parser;

import com.optisql.dto.ParsedJoin;
import com.optisql.dto.ParsedQuery;
import com.optisql.exception.SqlParseException;
import com.optisql.validator.QuerySafetyValidator;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.ExpressionVisitorAdapter;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.AllColumns;
import net.sf.jsqlparser.statement.select.AllTableColumns;
import net.sf.jsqlparser.statement.select.Join;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.statement.select.SelectItem;
import net.sf.jsqlparser.util.TablesNamesFinder;
import org.springframework.stereotype.Service;

@Service
public class JsqlParserParsedQueryParsingService implements ParsedQueryParsingService {

    private final QuerySafetyValidator querySafetyValidator;

    public JsqlParserParsedQueryParsingService(QuerySafetyValidator querySafetyValidator) {
        this.querySafetyValidator = querySafetyValidator;
    }

    @Override
    public ParsedQuery parse(String sql) throws SqlParseException {
        return parseStructured(sql).parsedQuery();
    }

    @Override
    public StructuredSqlParse parseStructured(String sql) throws SqlParseException {
        querySafetyValidator.validate(sql);
        if (sql == null || sql.isBlank()) {
            throw new SqlParseException("SQL must not be empty");
        }
        final Statement statement;
        try {
            statement = CCJSqlParserUtil.parse(sql);
        } catch (JSQLParserException e) {
            throw new SqlParseException("Invalid SQL: " + e.getMessage());
        }
        if (!(statement instanceof Select)) {
            throw new SqlParseException("Only SELECT statements are supported");
        }
        Select rootSelect = (Select) statement;

        TablesNamesFinder tablesNamesFinder = new TablesNamesFinder();
        List<String> tableNames = new ArrayList<>(tablesNamesFinder.getTableList(statement));

        LinkedHashSet<String> selectedColumns = new LinkedHashSet<>();
        LinkedHashSet<String> whereColumns = new LinkedHashSet<>();
        List<ParsedJoin> joins = new ArrayList<>();

        SelectTraversal.visitPlainSelects(rootSelect, plain -> {
            collectSelectColumns(plain, selectedColumns);
            collectWhereColumns(plain, whereColumns);
            collectJoins(plain, joins);
        });

        ParsedQuery parsedQuery = ParsedQuery.builder()
                .tableNames(List.copyOf(tableNames))
                .selectedColumns(new ArrayList<>(selectedColumns))
                .whereColumns(new ArrayList<>(whereColumns))
                .joins(List.copyOf(joins))
                .build();

        return new StructuredSqlParse(rootSelect, parsedQuery);
    }

    private static void collectSelectColumns(PlainSelect plain, Set<String> out) {
        List<SelectItem<?>> items = plain.getSelectItems();
        if (items == null) {
            return;
        }
        for (SelectItem<?> item : items) {
            Expression expr = item.getExpression();
            if (expr instanceof AllColumns) {
                out.add("*");
                continue;
            }
            if (expr instanceof AllTableColumns atc) {
                out.add(atc.getTable().getFullyQualifiedName() + ".*");
                continue;
            }
            ColumnCollector collector = new ColumnCollector();
            expr.accept(collector, null);
            if (!collector.names.isEmpty()) {
                out.addAll(collector.names);
            } else {
                String alias = item.getAliasName();
                out.add(alias != null && !alias.isBlank() ? alias : expr.toString());
            }
        }
    }

    private static void collectWhereColumns(PlainSelect plain, Set<String> out) {
        Expression where = plain.getWhere();
        if (where == null) {
            return;
        }
        ColumnCollector collector = new ColumnCollector();
        where.accept(collector, null);
        out.addAll(collector.names);
    }

    private static void collectJoins(PlainSelect plain, List<ParsedJoin> out) {
        List<Join> joinList = plain.getJoins();
        if (joinList == null) {
            return;
        }
        for (Join join : joinList) {
            out.add(toParsedJoin(join));
        }
    }

    private static ParsedJoin toParsedJoin(Join join) {
        String onClause = null;
        if (join.getOnExpression() != null) {
            onClause = join.getOnExpression().toString();
        } else if (join.getOnExpressions() != null && !join.getOnExpressions().isEmpty()) {
            onClause = join.getOnExpressions().stream()
                    .map(Object::toString)
                    .collect(Collectors.joining(" AND "));
        } else if (join.getUsingColumns() != null && !join.getUsingColumns().isEmpty()) {
            onClause = "USING ("
                    + join.getUsingColumns().stream()
                            .map(Column::getColumnName)
                            .collect(Collectors.joining(", "))
                    + ")";
        }
        return ParsedJoin.builder()
                .joinType(resolveJoinType(join))
                .rightTable(join.getRightItem().toString())
                .onClause(onClause)
                .build();
    }

    private static String resolveJoinType(Join join) {
        if (join.isNatural()) {
            return "NATURAL";
        }
        if (join.isCross()) {
            return "CROSS";
        }
        if (join.isFull()) {
            return "FULL";
        }
        if (join.isRight()) {
            return join.isOuter() ? "RIGHT OUTER" : "RIGHT";
        }
        if (join.isLeft()) {
            return join.isOuter() ? "LEFT OUTER" : "LEFT";
        }
        if (join.isInner()) {
            return "INNER";
        }
        if (join.isOuter()) {
            return "OUTER";
        }
        if (join.isSimple()) {
            return "INNER";
        }
        return "UNKNOWN";
    }

    private static final class ColumnCollector extends ExpressionVisitorAdapter<Void> {
        private final LinkedHashSet<String> names = new LinkedHashSet<>();

        @Override
        public <S> Void visit(Column column, S context) {
            names.add(column.getFullyQualifiedName());
            return super.visit(column, context);
        }
    }
}
