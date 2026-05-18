package com.optisql.optimizer.rules;

import com.optisql.dto.IssueSeverity;
import com.optisql.dto.OptimizationIssue;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(30)
public class MissingIndexSuggestionRule implements SqlOptimizationRule {

    public static final String RULE_ID = "WHERE_INDEX_CANDIDATE";

    @Override
    public String getRuleId() {
        return RULE_ID;
    }

    @Override
    public List<OptimizationIssue> evaluate(OptimizationRuleContext context) {
        List<String> whereCols = context.getParsedQuery().getWhereColumns();
        if (whereCols == null || whereCols.isEmpty()) {
            return List.of();
        }
        String distinctCols = whereCols.stream().distinct().collect(Collectors.joining(", "));
        return List.of(OptimizationIssue.builder()
                .ruleId(RULE_ID)
                .severity(IssueSeverity.INFO)
                .message("WHERE references columns that often benefit from indexes: "
                        + distinctCols
                        + ". Confirm composite or covering indexes match your predicates and join keys.")
                .build());
    }
}
