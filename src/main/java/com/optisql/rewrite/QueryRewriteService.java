package com.optisql.rewrite;

import com.optisql.exception.SqlParseException;
import com.optisql.parser.ParsedQueryParsingService;
import com.optisql.parser.StructuredSqlParse;
import java.util.ArrayList;
import java.util.List;
import net.sf.jsqlparser.statement.select.Select;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;
import org.springframework.stereotype.Service;

/**
 * Applies an ordered chain of {@link SqlRewriteStep} implementations (deterministic today; same
 * contract can host AI-backed steps later). Parses once, mutates the JSqlParser AST in place, then
 * deparshes — structure is preserved at the AST level; whitespace may normalize to JSqlParser's
 * default rendering.
 */
@Service
public class QueryRewriteService {

    private final ParsedQueryParsingService parsedQueryParsingService;
    private final List<SqlRewriteStep> steps;

    public QueryRewriteService(
            ParsedQueryParsingService parsedQueryParsingService, List<SqlRewriteStep> steps) {
        this.parsedQueryParsingService = parsedQueryParsingService;
        this.steps = new ArrayList<>(steps);
        this.steps.sort(AnnotationAwareOrderComparator.INSTANCE);
    }

    public String rewrite(String sql) throws SqlParseException {
        StructuredSqlParse structured = parsedQueryParsingService.parseStructured(sql);
        Select root = structured.rootSelect();
        RewriteContext ctx = new RewriteContext(sql, root);
        for (SqlRewriteStep step : steps) {
            step.apply(ctx);
        }
        return root.toString();
    }
}
