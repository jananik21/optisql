package com.optisql.optimizer.rules;

import com.optisql.dto.IssueSeverity;
import com.optisql.dto.OptimizationIssue;
import java.util.List;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(10)
public class SelectStarRule implements SqlOptimizationRule {

    public static final String RULE_ID = "SELECT_STAR";

    @Override
    public String getRuleId() {
        return RULE_ID;
    }

    @Override
    public List<OptimizationIssue> evaluate(OptimizationRuleContext context) {
        List<String> cols = context.getParsedQuery().getSelectedColumns();
        if (cols == null || cols.isEmpty()) {
            return List.of();
        }
        boolean usesStar =
                cols.stream().anyMatch(c -> "*".equals(c) || (c != null && c.endsWith(".*")));
        if (!usesStar) {
            return List.of();
        }
        return List.of(OptimizationIssue.builder()
                .ruleId(RULE_ID)
                .severity(IssueSeverity.WARNING)
                .message(
                        "SELECT * (or table.*) returns all columns; list only the columns you need for clearer contracts, less I/O, and safer schema changes.")
                .build());
    }
}
