package com.optisql.optimizer.rules;

import com.optisql.dto.IssueSeverity;
import com.optisql.dto.OptimizationIssue;
import com.optisql.parser.SelectTraversal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(40)
public class UnnecessaryDistinctRule implements SqlOptimizationRule {

    public static final String RULE_ID = "UNNECESSARY_DISTINCT";

    @Override
    public String getRuleId() {
        return RULE_ID;
    }

    @Override
    public List<OptimizationIssue> evaluate(OptimizationRuleContext context) {
        List<OptimizationIssue> findings = new ArrayList<>();

        SelectTraversal.visitPlainSelects(context.getRootSelect(), plain -> {
            if (plain.getDistinct() == null) {
                return;
            }
            if (plain.getGroupBy() != null) {
                findings.add(OptimizationIssue.builder()
                        .ruleId(RULE_ID)
                        .severity(IssueSeverity.WARNING)
                        .message(
                                "DISTINCT together with GROUP BY is often redundant because grouped rows are already unique per group key.")
                        .build());
            } else {
                boolean plainHasJoins = plain.getJoins() != null && !plain.getJoins().isEmpty();
                IssueSeverity severity = plainHasJoins ? IssueSeverity.INFO : IssueSeverity.WARNING;
                String message = plainHasJoins
                        ? "DISTINCT forces extra sort or hash work; with JOINs, verify it is required to remove duplicate logical rows."
                        : "DISTINCT may be unnecessary when each result row is already unique (for example by primary key); removing it can reduce sort/hash cost.";
                findings.add(OptimizationIssue.builder()
                        .ruleId(RULE_ID)
                        .severity(severity)
                        .message(message)
                        .build());
            }
        });

        return dedupeByMessage(findings);
    }

    private static List<OptimizationIssue> dedupeByMessage(List<OptimizationIssue> findings) {
        Set<String> seen = new LinkedHashSet<>();
        List<OptimizationIssue> out = new ArrayList<>();
        for (OptimizationIssue issue : findings) {
            if (seen.add(issue.getMessage())) {
                out.add(issue);
            }
        }
        return out;
    }
}
