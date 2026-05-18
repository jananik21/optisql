package com.optisql.optimizer.rules;

import com.optisql.dto.IssueSeverity;
import com.optisql.dto.OptimizationIssue;
import com.optisql.parser.SelectTraversal;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import net.sf.jsqlparser.statement.select.Select;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(20)
public class MissingLimitRule implements SqlOptimizationRule {

    public static final String RULE_ID = "MISSING_LIMIT";

    @Override
    public String getRuleId() {
        return RULE_ID;
    }

    @Override
    public List<OptimizationIssue> evaluate(OptimizationRuleContext context) {
        Select root = context.getRootSelect();
        if (root.getLimit() != null) {
            return List.of();
        }
        AtomicBoolean topFound = new AtomicBoolean(false);
        SelectTraversal.visitPlainSelects(root, plain -> {
            if (plain.getTop() != null) {
                topFound.set(true);
            }
        });
        if (topFound.get()) {
            return List.of();
        }
        return List.of(OptimizationIssue.builder()
                .ruleId(RULE_ID)
                .severity(IssueSeverity.INFO)
                .message(
                        "No LIMIT or TOP clause. Bounding large result sets protects the database, network, and application memory for interactive queries.")
                .build());
    }
}
