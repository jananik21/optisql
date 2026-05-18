package com.optisql.optimizer;

import com.optisql.dto.OptimizationIssue;
import com.optisql.exception.SqlParseException;
import com.optisql.optimizer.rules.OptimizationRuleContext;
import com.optisql.optimizer.rules.SqlOptimizationRule;
import com.optisql.parser.ParsedQueryParsingService;
import com.optisql.parser.StructuredSqlParse;
import java.util.ArrayList;
import java.util.List;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;
import org.springframework.stereotype.Service;

@Service
public class RuleBasedSqlOptimizationEngine {

    private final List<SqlOptimizationRule> rules;
    private final ParsedQueryParsingService parsedQueryParsingService;

    public RuleBasedSqlOptimizationEngine(
            List<SqlOptimizationRule> rules, ParsedQueryParsingService parsedQueryParsingService) {
        this.rules = new ArrayList<>(rules);
        this.rules.sort(AnnotationAwareOrderComparator.INSTANCE);
        this.parsedQueryParsingService = parsedQueryParsingService;
    }

    public List<OptimizationIssue> evaluate(String sql) throws SqlParseException {
        StructuredSqlParse structured = parsedQueryParsingService.parseStructured(sql);
        OptimizationRuleContext context =
                new OptimizationRuleContext(sql, structured.parsedQuery(), structured.rootSelect());
        List<OptimizationIssue> issues = new ArrayList<>();
        for (SqlOptimizationRule rule : rules) {
            issues.addAll(rule.evaluate(context));
        }
        return List.copyOf(issues);
    }
}
