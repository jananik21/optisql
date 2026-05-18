package com.optisql.optimizer.rules;

import com.optisql.dto.OptimizationIssue;
import java.util.List;

public interface SqlOptimizationRule {

    String getRuleId();

    List<OptimizationIssue> evaluate(OptimizationRuleContext context);
}
